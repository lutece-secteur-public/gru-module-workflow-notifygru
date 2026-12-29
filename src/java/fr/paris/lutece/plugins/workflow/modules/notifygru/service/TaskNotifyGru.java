/*
 * Copyright (c) 2002-2025, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.workflow.modules.notifygru.service;

import fr.paris.lutece.portal.service.util.RepeatedErrorLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;

import fr.paris.lutece.api.user.User;
import fr.paris.lutece.plugins.grubusiness.business.customer.Customer;
import fr.paris.lutece.plugins.grubusiness.business.demand.Demand;
import fr.paris.lutece.plugins.grubusiness.business.notification.BackofficeNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.BillingAccountBasedSMSNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.BroadcastNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.EmailAddress;
import fr.paris.lutece.plugins.grubusiness.business.notification.EmailNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.Event;
import fr.paris.lutece.plugins.grubusiness.business.notification.MyDashboardNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.notification.NotifyGruResponse;
import fr.paris.lutece.plugins.grubusiness.business.notification.SMSNotification;
import fr.paris.lutece.plugins.librarynotifygru.services.NotificationService;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.EventHistory;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.NotifyGruHistory;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflow.modules.notifygru.service.cache.NotifyGruCacheService;
import fr.paris.lutece.plugins.workflow.modules.notifygru.utils.constants.Constants;
import fr.paris.lutece.plugins.workflow.service.provider.MarkerProviderService;
import fr.paris.lutece.plugins.workflow.service.provider.ProviderManagerUtil;
import fr.paris.lutece.plugins.workflow.utils.WorkflowUtils;
import fr.paris.lutece.plugins.workflowcore.business.resource.ResourceHistory;
import fr.paris.lutece.plugins.workflowcore.business.state.State;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.provider.IMarkerProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProviderManager;
import fr.paris.lutece.plugins.workflowcore.service.provider.InfoMarker;
import fr.paris.lutece.plugins.workflowcore.service.resource.IResourceHistoryService;
import fr.paris.lutece.plugins.workflowcore.service.task.SimpleTask;
import fr.paris.lutece.portal.business.mailinglist.Recipient;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.mailinglist.AdminMailingListService;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import fr.paris.lutece.util.html.HtmlTemplate;

/**
 * TaskNotifyGru.
 */
@Dependent
@Named( "workflow-notifygru.taskNotifyGru" )
public class TaskNotifyGru extends SimpleTask
{
    private static final Logger LOGGER = LogManager.getLogger( );
    private static final RepeatedErrorLog NOTHING_SENT = new RepeatedErrorLog( LOGGER );
    private static final RepeatedErrorLog SENDING_ERRORS = new RepeatedErrorLog( LOGGER );
    /** The _task notify gru config service. */
    // SERVICES
    @Inject
    @Named( TaskNotifyGruConfigService.BEAN_SERVICE )
    private ITaskConfigService _taskNotifyGruConfigService;

    /** The _task notify gru history service. */
    @Inject
    @Named( NotifyGruHistoryService.BEAN_SERVICE )
    private INotifyGruHistoryService _taskNotifyGruHistoryService;

    @Inject
    private IResourceHistoryService _resourceHistoryService;

    @Inject
    private NotifyGruCacheService _notifyGruCacheService;
    
    @Inject
    private NotificationService _notifyGruSenderService;

    /**
     * {@inheritDoc}
     *
     * Without alternative state on the action, a failure is not returned: it would leave the resource stuck in its current state.
     */
    @Override
    public boolean processTaskWithResult( int nIdResource, String strResourceType, int nIdResourceHistory, HttpServletRequest request, Locale locale,
            User user )
    {
        boolean bSuccess = sendNotification( nIdResourceHistory, request );

        return bSuccess || !hasAlternativeState( );
    }

    /**
     * Tells if the action of the task has an alternative state.
     *
     * @return true if an alternative state is configured
     */
    private boolean hasAlternativeState( )
    {
        State alternativeState = getAction( ).getAlternativeStateAfter( );

        return alternativeState != null && alternativeState.getId( ) > 0;
    }

    /**
     * Builds and sends the notification, and saves its history. An error status is a failure even if the notifier gives no error detail.
     *
     * @param nIdResourceHistory
     *            the resource history id
     * @param request
     *            the request
     * @return false if the notification could not be sent, true if it was sent or if there was nothing to send
     */
    private boolean sendNotification( int nIdResourceHistory, HttpServletRequest request )
    {
        /* Task Config form cache, it can't be null due to getNotifyGruConfigFromCache algorithm */
        TaskNotifyGruConfig config = _notifyGruCacheService.getNotifyGruConfigFromCache( _taskNotifyGruConfigService, this.getId( ) );

        String strProviderManagerId = ProviderManagerUtil.fetchProviderManagerId( config.getIdSpringProvider( ) );
        String strProviderId = ProviderManagerUtil.fetchProviderId( config.getIdSpringProvider( ) );
        IProviderManager providerManager = ProviderManagerUtil.retrieveProviderManager( strProviderManagerId );

        if ( providerManager == null )
        {
            NOTHING_SENT.errorWithoutException( "provider." + getId( ), StringUtils.isBlank( strProviderManagerId )
                    ? "The task " + getId( ) + " is not configured: nobody is notified (resource history " + nIdResourceHistory + ")"
                    : "The task " + getId( ) + " cannot find its provider manager '" + strProviderManagerId + "': nobody is notified (resource history " + nIdResourceHistory + ")" );
            return false;
        }

        ResourceHistory resourceHistory = _resourceHistoryService.findByPrimaryKey( nIdResourceHistory );
        IProvider provider = providerManager.createProvider( strProviderId, resourceHistory, request );

        if ( provider == null )
        {
            NOTHING_SENT.errorWithoutException( "provider." + getId( ), "The task " + getId( ) + " cannot find its provider '" + config.getIdSpringProvider( )
                    + "': nobody is notified (resource history " + nIdResourceHistory + ")" );
            return false;
        }
        NOTHING_SENT.end( "provider." + getId( ) );

        NotifyGruHistory notifyGruHistory = new NotifyGruHistory( );
        notifyGruHistory.setIdTask( this.getId( ) );
        notifyGruHistory.setIdResourceHistory( nIdResourceHistory );

        Map<String, Collection<InfoMarker>> markers = findMarkers( resourceHistory, strProviderManagerId, provider, config.getMarkerProviders( ),
                request );
        NotifyGruMarkers.RichMarkers richMarkers = NotifyGruMarkers.getRichMarkers( );
        MarkerModels model = new MarkerModels( NotifyGruMarkers.toHtmlModel( markers, richMarkers ), NotifyGruMarkers.toTextModel( markers, richMarkers ) );

        Notification notificationObject = buildNotification( config, provider );

        EmailNotification emailNotification = null;

        boolean bNotifEmpty = true;

        if ( config.isActiveOngletEmail( ) && StringUtils.isNotBlank( provider.provideCustomerEmail( ) ) )
        {
            emailNotification = buildEmailNotification( config, provider, model );
            notificationObject.setEmailNotification( emailNotification );
            notifyGruHistory.setEmail( NotificationToHistory.populateEmail( config, emailNotification ) );
            bNotifEmpty = false;
        }

        MyDashboardNotification myDashBoardNotification = null;

        if ( config.isActiveOngletGuichet( ) && StringUtils.isNotBlank( provider.provideCustomerConnectionId( ) ) )
        {
            myDashBoardNotification = buildMyDashboardNotification( config, model );
            notificationObject.setMyDashboardNotification( myDashBoardNotification );
            notifyGruHistory.setGuichet( NotificationToHistory.populateGuichet( config, myDashBoardNotification ) );
            bNotifEmpty = false;
        }

        SMSNotification smsNotification = null;

        if ( config.isActiveOngletSMS( ) && StringUtils.isNotBlank( provider.provideCustomerMobilePhone( ) ) )
        {
            smsNotification = buildSMSNotification( config, provider, model );
            notificationObject.setSmsNotification( smsNotification );
            notifyGruHistory.setSMS( NotificationToHistory.populateSMS( config, smsNotification ) );
            bNotifEmpty = false;
        }

        BackofficeNotification backofficeNotification = null;

        if ( config.isActiveOngletAgent( ) )
        {
            backofficeNotification = buildBackofficeNotification( config, model );
            notificationObject.setBackofficeNotification( backofficeNotification );
            notifyGruHistory.setAgent( NotificationToHistory.populateAgent( config, backofficeNotification ) );
            bNotifEmpty = false;
        }

        BroadcastNotification broadcastNotification = null;

        if ( config.isActiveOngletBroadcast( ) )
        {
            broadcastNotification = buildBroadcastNotification( config, model );

            if ( !broadcastNotification.getRecipient( ).isEmpty( ) )
            {
                notificationObject.addBroadcastEmail( broadcastNotification );
                notifyGruHistory.setBroadCast( NotificationToHistory.populateBroadcast( config, broadcastNotification ) );
                bNotifEmpty = false;
            }
        }

        if ( bNotifEmpty )
        {
            boolean bUserChannel = config.isActiveOngletEmail( ) || config.isActiveOngletGuichet( ) || config.isActiveOngletSMS( );
            if ( config.isActiveOngletBroadcast( ) || !bUserChannel )
            {
                // the configuration of the task sends nothing to anybody
                NOTHING_SENT.warnWithoutException( String.valueOf( getId( ) ), "The task " + getId( ) + " sends no notification: "
                        + ( config.isActiveOngletBroadcast( ) ? "the broadcast found no recipient, neither in its configuration nor in the data of the resource" : "no channel is active in its configuration" ) );
            }
            else
            {
                LOGGER.debug( "Task {}, resource history {}: nothing sent, the user has no contact for the active channels", getId( ), nIdResourceHistory );
            }
        }

        // crm status id
        notifyGruHistory.setCrmStatusId( config.getCrmStatusId( ) );

        boolean bSuccess = true;

        if ( !bNotifEmpty )
        {
            try
            {
                NotifyGruResponse response = _notifyGruSenderService.send( notificationObject );

                boolean bHasErrors = response.getErrors( ) != null && !response.getErrors( ).isEmpty( );
                bSuccess = !bHasErrors && !NotifyGruResponse.STATUS_ERROR.equals( response.getStatus( ) );

                if ( !bSuccess )
                {
                    EventHistory event = new EventHistory( );

                    event.setStatus( NotifyGruResponse.STATUS_ERROR );
                    // the message of the service stays in the history: it may quote the notification
                    NOTHING_SENT.errorWithoutException( "refused." + getId( ), "The notification of the task " + getId( ) + " was refused by the service, status "
                            + ( bHasErrors ? response.getErrors( ).get( 0 ).getStatus( ) : response.getStatus( ) ) + " (resource history " + nIdResourceHistory + ")" );

                    if ( bHasErrors )
                    {
                        event.setCode( response.getErrors( ).get( 0 ).getStatus( ) );
                        event.setMessage( response.getErrors( ).get( 0 ).getMessage( ) );
                    }

                    notifyGruHistory.setEvent( event );
                }
                else
                    if ( response.getWarnings( ) != null && !response.getWarnings( ).isEmpty( ) )
                    {
                        EventHistory event = new EventHistory( );
                        event.setStatus( NotifyGruResponse.STATUS_WARNING );

                        StringBuilder msg = new StringBuilder( );
                        for ( Event notificationEvent : response.getWarnings( ) )
                        {
                            msg.append( notificationEvent.getType( ) ).append( " " );
                            msg.append( notificationEvent.getStatus( ) ).append( " " );
                            msg.append( notificationEvent.getMessage( ) ).append( " | " );
                        }
                        event.setMessage( msg.toString( ) );

                        notifyGruHistory.setEvent( event );
                    }
            }
            catch
            ( Exception e )
            {
                bSuccess = false;

                // the messages may quote the notification or the answer of the service: only the stack is written
                // one line for each resource, the stack is counted: the service may be down for hundreds of them
                LOGGER.error( "Unable to send the notification of the task {}, resource history {}: {}", getId( ), nIdResourceHistory, RepeatedErrorLog.describe( e ) );
                SENDING_ERRORS.errorWithoutMessages( "task." + getId( ), "Stack of the last notification of the task " + getId( ) + " not sent", e );

                EventHistory event = new EventHistory( );

                event.setStatus( NotifyGruResponse.STATUS_ERROR );
                event.setMessage( e.getLocalizedMessage( ) );

                notifyGruHistory.setEvent( event );
            }

            _taskNotifyGruHistoryService.create( notifyGruHistory, WorkflowUtils.getPlugin( ) );
        }

        return bSuccess;
    }

    /**
     * Builds an {@link Notification} object
     *
     * @param config
     *            the task configuration
     * @param provider
     *            the provider
     * @return the {@link Notification} object
     */
    private Notification buildNotification( TaskNotifyGruConfig config, IProvider provider )
    {
        Notification notification = new Notification( );

        Demand demand = new Demand( );

        demand.setStatusId( config.getDemandStatus( ) );
        demand.setReference( provider.provideDemandReference( ) );
        notification.setDate( System.currentTimeMillis( ) );
        demand.setId( provider.provideDemandId( ) );
        demand.setTypeId( provider.provideDemandTypeId( ) );
        demand.setSubtypeId( provider.provideDemandSubtypeId( ) );
        demand.setMaxSteps( config.getDemandMaxStepGuichet( ) );
        demand.setCurrentStep( config.getDemandUserCurrentStepGuichet( ) );

        Customer customer = new Customer( );
        customer.setId( provider.provideCustomerId( ) );
        customer.setConnectionId( provider.provideCustomerConnectionId( ) );
        customer.setEmail( provider.provideCustomerEmail( ) );
        demand.setCustomer( customer );
        notification.setDemand( demand );

        return notification;
    }

    /**
     * Builds an {@link MyDashboardNotification} object
     *
     * @param config
     *            the task configuration
     * @param model
     *            the models of the markers
     * @return the {@link MyDashboardNotification} object
     */
    private MyDashboardNotification buildMyDashboardNotification( TaskNotifyGruConfig config, MarkerModels model )
    {
        MyDashboardNotification userDashBoard = new MyDashboardNotification( );

        userDashBoard.setStatusId( config.getCrmStatusId( ) );
        userDashBoard.setStatusText( replaceMarkersInText( config.getStatustextGuichet( ), model.text( ) ) );
        userDashBoard.setSenderName( config.getSenderNameGuichet( ) );
        userDashBoard.setSubject( replaceMarkersInText( config.getSubjectGuichet( ), model.text( ) ) );
        userDashBoard.setMessage( replaceMarkers( config.getMessageGuichet( ), model.html( ) ) );
        userDashBoard.setData( StringUtils.EMPTY );

        return userDashBoard;
    }

    /**
     * Builds an {@link BackofficeNotification} object
     *
     * @param config
     *            the task configuration
     * @param model
     *            the models of the markers
     * @return the {@link BackofficeNotification} object
     */
    private BackofficeNotification buildBackofficeNotification( TaskNotifyGruConfig config, MarkerModels model )
    {
        BackofficeNotification userAgent = new BackofficeNotification( );

        userAgent.setStatusText( replaceMarkersInText( config.getStatustextAgent( ), model.text( ) ) );
        userAgent.setMessage( replaceMarkers( config.getMessageAgent( ), model.html( ) ) );

        return userAgent;
    }

    /**
     * Builds an {@link SMSNotification} object
     *
     * @param config
     *            the task configuration
     * @param provider
     *            the provider
     * @param model
     *            the models of the markers
     * @return the {@link SMSNotification} object
     */
    private <T extends SMSNotification> T buildSMSNotification( TaskNotifyGruConfig config, IProvider provider, MarkerModels model )
    {
        if ( !config.isBillingAccountBasedSmsNotification( ) )
        {
            SMSNotification userSMS = new BillingAccountBasedSMSNotification( );
            userSMS.setMessage( replaceMarkersInText( config.getMessageSMS( ), model.text( ) ) );
            userSMS.setPhoneNumber( provider.provideCustomerMobilePhone( ) );
            userSMS.setSenderName( provider.provideSmsSender( ) );
            return (T) userSMS;
        }
        else
        {
            BillingAccountBasedSMSNotification billingAccountUserSMS = new BillingAccountBasedSMSNotification( );
            billingAccountUserSMS.setMessage( replaceMarkersInText( config.getMessageSMS( ), model.text( ) ) );
            billingAccountUserSMS.setPhoneNumber( provider.provideCustomerMobilePhone( ) );
            billingAccountUserSMS.setSenderName( provider.provideSmsSender( ) );
            billingAccountUserSMS.setBillingAccount( config.getBillingAccountSMS( ) );
            billingAccountUserSMS.setBillingGroup( config.getBillingGroupSMS( ) );
            return (T) billingAccountUserSMS;
        }
    }

    /**
     * Builds an {@link EmailNotification} object
     *
     * @param config
     *            the task configuration
     * @param provider
     *            the provider
     * @param model
     *            the models of the markers
     * @return the {@link EmailNotification} object
     */
    private EmailNotification buildEmailNotification( TaskNotifyGruConfig config, IProvider provider, MarkerModels model )
    {
        EmailNotification userEmailNotification = new EmailNotification( );

        userEmailNotification.setSenderName( config.getSenderNameEmail( ) );
        userEmailNotification.setSenderEmail( config.getSenderEmail( ) );
        userEmailNotification.setRecipient( provider.provideCustomerEmail( ) );
        userEmailNotification.setSubject( replaceMarkersInText( config.getSubjectEmail( ), model.text( ) ) );
        userEmailNotification.setMessage( replaceMarkers( config.getMessageEmail( ), model.html( ) ) );
        userEmailNotification.setCc( replaceSemicolons( config.getRecipientsCcEmail( ) ) );
        userEmailNotification.setBcc( replaceSemicolons( config.getRecipientsCciEmail( ) ) );

        return userEmailNotification;
    }

    /**
     * Replaces the semicolons in a list of recipients
     *
     * @param strMessage
     *            the message
     * @return the message with semicolons replaced
     */
    private String replaceSemicolons( String strMessage )
    {
        if ( StringUtils.isEmpty( strMessage ) )
        {
            return strMessage;
        }
        return strMessage.replace( ';', ',' );
    }

    /**
     * Builds an {@link BroadcastNotification} object
     *
     * @param config
     *            the task configuration
     * @param model
     *            the models of the markers
     * @return the {@link BroadcastNotification} object
     */
    private BroadcastNotification buildBroadcastNotification( TaskNotifyGruConfig config, MarkerModels model )
    {
        BroadcastNotification broadcastNotification = new BroadcastNotification( );

        List<String> listRecipientBroadcast = new ArrayList<>( );

        if ( StringUtils.isNotEmpty( config.getEmailBroadcast( ) ) )
        {
            String strRecipientBroadcast = replaceMarkersInText( config.getEmailBroadcast( ), model.text( ) );
            listRecipientBroadcast.addAll( extractEmails( strRecipientBroadcast ) );
        }

        if ( config.getIdMailingListBroadcast( ) > 0 )
        {
            Collection<Recipient> listRecipients = AdminMailingListService.getRecipients( config.getIdMailingListBroadcast( ) );

            for ( Recipient recipient : listRecipients )
            {
                listRecipientBroadcast.add( recipient.getEmail( ) );
            }
        }

        String strRecipientCcBroadcast = StringUtils.EMPTY;

        if ( StringUtils.isNotEmpty( config.getRecipientsCcBroadcast( ) ) )
        {
            strRecipientCcBroadcast = replaceMarkersInText( config.getRecipientsCcBroadcast( ), model.text( ) );
        }

        broadcastNotification.setSenderName( config.getSenderNameBroadcast( ) );
        broadcastNotification.setSenderEmail( config.getSenderEmail( ) );
        broadcastNotification.setRecipient( buildEmailAddresses( listRecipientBroadcast ) );
        broadcastNotification.setSubject( replaceMarkersInText( config.getSubjectBroadcast( ), model.text( ) ) );
        broadcastNotification.setMessage( replaceMarkers( config.getMessageBroadcast( ), model.html( ) ) );
        broadcastNotification.setCc( buildEmailAddresses( extractEmails( strRecipientCcBroadcast ) ) );
        broadcastNotification.setBcc( buildEmailAddresses( extractEmails( config.getRecipientsCciBroadcast( ) ) ) );

        return broadcastNotification;
    }

    /**
     * Transfor a list of String mail into a list of EmailAddress
     * @param emails the list of String mail
     * @return the list of EmailAddress
     */
    private List<EmailAddress> buildEmailAddresses( List<String> emails )
    {
        return EmailAddress.buildEmailAddresses( emails.toArray( new String [ 0 ] ) );
    }

    /**
     * Extracts the emails from the raw emails string,
     * removes any empty entries, and delete \r or \n or \t character.
     * @param rawEmails the raw emails
     * @return the list of emails
     */
    private List<String> extractEmails( String rawEmails )
    {
        if ( StringUtils.isBlank( rawEmails ) )
        {
            return Collections.emptyList( );
        }

        return Arrays.stream( rawEmails.split( Constants.SEMICOLON ) )
                .filter( StringUtils::isNotBlank )
                .map( email -> email.replaceAll( "[\\r\\n\\t ]", "" ) )
                .collect( Collectors.toList( ) );
    }

    /**
     * Finds the NotifyGru markers, by provider: the rich markers can be declared for one provider
     * ({@link NotifyGruMarkers}).
     *
     * @param resourceHistory
     *            the resource history
     * @param strProviderManagerId
     *            the id of the provider manager, which identifies the markers of the provider
     * @param provider
     *            the provider
     * @param listMarkerProviderIds
     *            the list of marker provider ids
     * @param request
     *            the request
     * @return the NotifyGru markers by provider id, the provider first, then the marker providers in their order
     */
    private Map<String, Collection<InfoMarker>> findMarkers( ResourceHistory resourceHistory, String strProviderManagerId, IProvider provider,
            List<String> listMarkerProviderIds, HttpServletRequest request )
    {
        Map<String, Collection<InfoMarker>> mapMarkers = new LinkedHashMap<>( );
        mapMarkers.put( strProviderManagerId, new ArrayList<>( provider.provideMarkerValues( ) ) );

        for ( String strMarkerProviderId : listMarkerProviderIds )
        {
            IMarkerProvider markerProvider = MarkerProviderService.getInstance( ).find( strMarkerProviderId );

            if ( markerProvider != null )
            {
                mapMarkers.computeIfAbsent( markerProvider.getId( ), k -> new ArrayList<>( ) )
                        .addAll( markerProvider.provideMarkerValues( resourceHistory, this, request ) );
            }
        }

        return mapMarkers;
    }

    /**
     * Replaces the markers in the specified HTML message (guichet, agent, email and broadcast messages). The message is a
     * FreeMarker template rendered with HTML auto-escaping (LUT-33153): the text the administrator entered keeps its
     * tags, the marker values (the user's data) are escaped.
     *
     * @param strMessage
     *            the message
     * @param model
     *            the model of the HTML messages
     * @return the message with markers replaced
     */
    private String replaceMarkers( String strMessage, Map<String, Object> model )
    {
        HtmlTemplate template = AppTemplateService.getTemplateFromStringFtl( strMessage, Locale.FRENCH, model );
        return template.getHtml( );
    }

    /**
     * Replaces the markers in the specified plain text (SMS message, subjects, status texts, recipient lists): text, not
     * HTML, so the marker values must not stay HTML-escaped.
     *
     * @param strText
     *            the text
     * @param model
     *            the model of the text fields
     * @return the text with markers replaced
     */
    private String replaceMarkersInText( String strText, Map<String, Object> model )
    {
        return toPlainText( replaceMarkers( strText, model ) );
    }

    /**
     * Turns the rendering of a text template back into plain text: every string template is rendered with HTML
     * auto-escaping, which writes the &lt; &gt; &amp; &quot; ' of the marker values as entities; a SMS, a mail subject
     * or a status text would show them. The entities are decoded once.
     *
     * @param strRendered
     *            the rendered text
     * @return the plain text
     */
    static String toPlainText( String strRendered )
    {
        return StringEscapeUtils.unescapeHtml4( strRendered );
    }

    /**
     * The two models of the notification texts: the HTML messages (rich markers as sanitized markup) and the text fields
     * (rich markers as plain text).
     *
     * @param html
     *            the model of the HTML messages
     * @param text
     *            the model of the text fields
     */
    private record MarkerModels( Map<String, Object> html, Map<String, Object> text )
    {
    }

    /*
     * (non-Javadoc)
     *
     * @see fr.paris.lutece.plugins.workflowcore.service.task.SimpleTask#doRemoveConfig()
     */
    @Override
    public void doRemoveConfig( )
    {
        _taskNotifyGruConfigService.remove( this.getId( ) );
        _taskNotifyGruHistoryService.removeByTask( this.getId( ), WorkflowUtils.getPlugin( ) );
    }

    /**
     * {@inheritDoc}
     *
     * @param nIdHistory
     */
    @Override
    public void doRemoveTaskInformation( int nIdHistory )
    {
        _taskNotifyGruHistoryService.removeByHistory( nIdHistory, this.getId( ), WorkflowUtils.getPlugin( ) );
    }

    /**
     * {@inheritDoc}
     *
     * @param locale
     * @return
     */
    @Override
    public String getTitle( Locale locale )
    {
        return I18nService.getLocalizedString( Constants.TITLE_NOTIFY, locale );
    }

}
