/*
 * Copyright (c) 2002-2026, City of Paris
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

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import fr.paris.lutece.plugins.grubusiness.business.notification.EnumNotificationType;
import fr.paris.lutece.plugins.grubusiness.business.notification.Event;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.notification.NotifyGruResponse;
import fr.paris.lutece.plugins.grubusiness.service.notification.INotifierServiceProvider;
import fr.paris.lutece.plugins.librarynotifygru.services.NotificationService;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.NotifyGruHistory;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflow.service.provider.ProviderManagerUtil;
import fr.paris.lutece.plugins.workflowcore.business.action.Action;
import fr.paris.lutece.plugins.workflowcore.business.resource.ResourceHistory;
import fr.paris.lutece.plugins.workflowcore.business.state.State;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.provider.AbstractProviderManager;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.ProviderDescription;
import fr.paris.lutece.plugins.workflowcore.service.resource.IResourceHistoryService;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.portal.service.spring.SpringContextService;
import fr.paris.lutece.test.LuteceTestCase;

/**
 * Tests the result given to the workflow by TaskNotifyGru.
 */
public class TaskNotifyGruTest extends LuteceTestCase
{
    private static final String PROVIDER_MANAGER_ID = "workflow-notifygru.testProviderManager";
    private static final String UNKNOWN_PROVIDER_ID = "unknown";
    private static final String FIELD_NOTIFIERS = "_notifiers";
    private static final int ID_ALTERNATIVE_STATE = 2;
    private static final int ID_NO_STATE = -1;

    private static int _nIdTask = 900000;

    private final List<NotifyGruHistory> _listHistory = new ArrayList<>( );
    private Object _initialNotifiers;
    private TaskNotifyGruConfig _config;

    @Override
    protected void setUp( ) throws Exception
    {
        super.setUp( );

        ConfigurableApplicationContext context = (ConfigurableApplicationContext) SpringContextService.getContext( );

        if ( !context.containsBean( PROVIDER_MANAGER_ID ) )
        {
            context.getBeanFactory( ).registerSingleton( PROVIDER_MANAGER_ID, new TestProviderManager( ) );
        }

        _initialNotifiers = ReflectionTestUtils.getField( NotificationService.class, FIELD_NOTIFIERS );

        _config = new TaskNotifyGruConfig( );
        _config.setIdSpringProvider( ProviderManagerUtil.buildCompleteProviderId( PROVIDER_MANAGER_ID, "provider" ) );
        _config.setMarkerProviders( new ArrayList<>( ) );
        _config.setActiveOngletAgent( true );
        _config.setMessageAgent( "message" );
        _config.setStatustextAgent( "status" );
    }

    @Override
    protected void tearDown( ) throws Exception
    {
        ReflectionTestUtils.setField( NotificationService.class, FIELD_NOTIFIERS, _initialNotifiers );
        super.tearDown( );
    }

    public void testNotificationSent( )
    {
        assertTrue( process( response( NotifyGruResponse.STATUS_RECEIVED ), ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
    }

    public void testNotificationSentWithWarnings( )
    {
        NotifyGruResponse response = response( NotifyGruResponse.STATUS_RECEIVED );
        response.getWarnings( ).add( new Event( ) );

        assertTrue( process( response, ID_ALTERNATIVE_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_WARNING, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    public void testResponseWithErrors( )
    {
        NotifyGruResponse response = response( NotifyGruResponse.STATUS_ERROR );
        response.getErrors( ).add( new Event( ) );

        assertFalse( process( response, ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    public void testErrorStatusWithoutDetail( )
    {
        assertFalse( process( response( NotifyGruResponse.STATUS_ERROR ), ID_ALTERNATIVE_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    public void testExceptionWhenSending( )
    {
        assertFalse( process( null, ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    public void testFailureWithoutAlternativeState( )
    {
        assertTrue( process( null, ID_NO_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    public void testNothingToSend( )
    {
        _config.setActiveOngletAgent( false );

        assertTrue( process( null, ID_ALTERNATIVE_STATE ) );
        assertTrue( _listHistory.isEmpty( ) );
    }

    public void testProviderManagerNotFound( )
    {
        _config.setIdSpringProvider( ProviderManagerUtil.buildCompleteProviderId( "unknown", "provider" ) );

        assertFalse( process( null, ID_ALTERNATIVE_STATE ) );
        assertTrue( process( null, ID_NO_STATE ) );
    }

    public void testProviderNotFound( )
    {
        _config.setIdSpringProvider( ProviderManagerUtil.buildCompleteProviderId( PROVIDER_MANAGER_ID, UNKNOWN_PROVIDER_ID ) );

        assertFalse( process( null, ID_ALTERNATIVE_STATE ) );
        assertTrue( process( null, ID_NO_STATE ) );
    }

    /**
     * Processes the task with a notifier giving the response.
     *
     * @param response the response, or null to make the notifier throw an exception
     * @param nIdAlternativeState the id of the alternative state of the action
     * @return the result of the task
     */
    private boolean process( NotifyGruResponse response, int nIdAlternativeState )
    {
        ReflectionTestUtils.setField( NotificationService.class, FIELD_NOTIFIERS, Collections.singletonList( new TestNotifier( response ) ) );

        State alternativeState = new State( );
        alternativeState.setId( nIdAlternativeState );

        Action action = new Action( );
        action.setAlternativeStateAfter( alternativeState );

        TaskNotifyGru task = new TaskNotifyGru( );
        task.setId( ++_nIdTask );
        task.setAction( action );
        ReflectionTestUtils.setField( task, "_taskNotifyGruConfigService", stub( ITaskConfigService.class, ( proxy, method, args ) -> _config ) );
        ReflectionTestUtils.setField( task, "_resourceHistoryService",
                stub( IResourceHistoryService.class, ( proxy, method, args ) -> new ResourceHistory( ) ) );
        ReflectionTestUtils.setField( task, "_taskNotifyGruHistoryService", stub( INotifyGruHistoryService.class, ( proxy, method, args ) -> {
            _listHistory.add( (NotifyGruHistory) args [0] );
            return null;
        } ) );

        return task.processTaskWithResult( 1, "test", 1, null, Locale.FRENCH, null );
    }

    private static NotifyGruResponse response( String strStatus )
    {
        NotifyGruResponse response = new NotifyGruResponse( );
        response.setStatus( strStatus );

        return response;
    }

    private static <T> T stub( Class<T> type, InvocationHandler handler )
    {
        return type.cast( Proxy.newProxyInstance( type.getClassLoader( ), new Class<?> [ ] {
                type
        }, handler ) );
    }

    /**
     * Notifier giving a fixed response, or throwing an exception if it has none.
     */
    private static class TestNotifier implements INotifierServiceProvider
    {
        private final NotifyGruResponse _response;

        TestNotifier( NotifyGruResponse response )
        {
            _response = response;
        }

        @Override
        public String getName( )
        {
            return "test";
        }

        @Override
        public List<EnumNotificationType> getNotificationTypes( )
        {
            return Collections.emptyList( );
        }

        @Override
        public NotifyGruResponse process( Notification notification )
        {
            if ( _response == null )
            {
                throw new IllegalStateException( "Notifier unavailable" );
            }

            return _response;
        }
    }

    /**
     * Provider manager giving a provider without customer data.
     */
    private static class TestProviderManager extends AbstractProviderManager
    {
        TestProviderManager( )
        {
            super( PROVIDER_MANAGER_ID );
        }

        @Override
        public Collection<ProviderDescription> getAllProviderDescriptions( ITask task )
        {
            return Collections.emptyList( );
        }

        @Override
        public ProviderDescription getProviderDescription( String strProviderId )
        {
            return null;
        }

        @Override
        public IProvider createProvider( String strProviderId, ResourceHistory resourceHistory, HttpServletRequest request )
        {
            if ( UNKNOWN_PROVIDER_ID.equals( strProviderId ) )
            {
                return null;
            }

            return stub( IProvider.class,
                    ( proxy, method, args ) -> Collection.class.equals( method.getReturnType( ) ) ? new ArrayList<>( ) : null );
        }
    }
}
