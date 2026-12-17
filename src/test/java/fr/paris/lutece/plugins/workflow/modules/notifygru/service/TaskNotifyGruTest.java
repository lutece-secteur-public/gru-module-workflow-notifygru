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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.grubusiness.business.notification.Event;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.EnumGenericStatus;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.notification.NotifyGruResponse;
import fr.paris.lutece.plugins.librarynotifygru.services.NotificationService;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.NotifyGruHistory;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflow.modules.notifygru.service.cache.NotifyGruCacheService;
import fr.paris.lutece.plugins.workflow.service.provider.ProviderManagerUtil;
import fr.paris.lutece.plugins.workflowcore.business.action.Action;
import fr.paris.lutece.plugins.workflowcore.business.resource.ResourceHistory;
import fr.paris.lutece.plugins.workflowcore.business.state.State;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProviderManager;
import fr.paris.lutece.plugins.workflowcore.service.provider.ProviderDescription;
import fr.paris.lutece.plugins.workflowcore.service.resource.IResourceHistoryService;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tests the result given to the workflow by TaskNotifyGru.
 */
public class TaskNotifyGruTest extends LuteceTestCase
{
    private static final String PROVIDER_MANAGER_ID = "workflow-notifygru.testProviderManager";
    private static final String UNKNOWN_PROVIDER_ID = "unknown";
    private static final int ID_ALTERNATIVE_STATE = 2;
    private static final int ID_NO_STATE = -1;

    private final List<NotifyGruHistory> _listHistory = new ArrayList<>( );
    private final List<Notification> _listSent = new ArrayList<>( );
    private TaskNotifyGruConfig _config;

    /**
     * Prepares a configuration that notifies the agents only.
     */
    @BeforeEach
    public void initConfig( )
    {
        _listHistory.clear( );
        _listSent.clear( );
        _config = new TaskNotifyGruConfig( );
        _config.setIdSpringProvider( ProviderManagerUtil.buildCompleteProviderId( PROVIDER_MANAGER_ID, "provider" ) );
        _config.setMarkerProviders( new ArrayList<>( ) );
        _config.setActiveOngletAgent( true );
        _config.setMessageAgent( "message" );
        _config.setStatustextAgent( "status" );
    }

    @Test
    public void testNotificationSent( ) throws ReflectiveOperationException
    {
        assertTrue( process( response( NotifyGruResponse.STATUS_RECEIVED ), ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
    }

    /**
     * A task saved by 3.0.x with the "closed demand" checkbox unchecked has demand_status = 0, and the upgrade to 3.1.0 leaves it
     * at 0 (only 1 becomes CLOSED). Until somebody reopens its configuration, the task must send what 3.0.x sent: 3.0.1 built the
     * demand with demand.setStatusId( config.getDemandStatus( ) ), so the status id 0.
     */
    @Test
    public void testTaskWithoutGenericStatusSendsTheStatusOfVersion30( ) throws ReflectiveOperationException
    {
        _config.setDemandStatus( 0 );

        assertTrue( process( response( NotifyGruResponse.STATUS_RECEIVED ), ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listSent.size( ) );
        assertEquals( 0, _listSent.get( 0 ).getDemand( ).getStatusId( ) );
    }

    /**
     * A task migrated from the checked box (1 -> 15) or configured with a generic status sends that status.
     */
    @Test
    public void testTaskWithGenericStatusSendsIt( ) throws ReflectiveOperationException
    {
        _config.setDemandStatus( EnumGenericStatus.CLOSED.getStatusId( ) );

        assertTrue( process( response( NotifyGruResponse.STATUS_RECEIVED ), ID_ALTERNATIVE_STATE ) );
        assertEquals( EnumGenericStatus.CLOSED.getStatusId( ).intValue( ), _listSent.get( 0 ).getDemand( ).getStatusId( ) );
    }

    @Test
    public void testNotificationSentWithWarnings( ) throws ReflectiveOperationException
    {
        NotifyGruResponse response = response( NotifyGruResponse.STATUS_RECEIVED );
        response.getWarnings( ).add( new Event( ) );

        assertTrue( process( response, ID_ALTERNATIVE_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_WARNING, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    @Test
    public void testResponseWithErrors( ) throws ReflectiveOperationException
    {
        NotifyGruResponse response = response( NotifyGruResponse.STATUS_ERROR );
        Event error = new Event( );
        error.setStatus( "500" );
        error.setMessage( "Invalid address" );
        response.getErrors( ).add( error );

        assertFalse( process( response, ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
        assertEquals( "500", _listHistory.get( 0 ).getEvent( ).getCode( ) );
        assertEquals( "Invalid address", _listHistory.get( 0 ).getEvent( ).getMessage( ) );
    }

    @Test
    public void testErrorStatusWithoutDetail( ) throws ReflectiveOperationException
    {
        assertFalse( process( response( NotifyGruResponse.STATUS_ERROR ), ID_ALTERNATIVE_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    @Test
    public void testExceptionWhenSending( ) throws ReflectiveOperationException
    {
        assertFalse( process( null, ID_ALTERNATIVE_STATE ) );
        assertEquals( 1, _listHistory.size( ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    @Test
    public void testFailureWithoutAlternativeState( ) throws ReflectiveOperationException
    {
        assertTrue( process( null, ID_NO_STATE ) );
        assertEquals( NotifyGruResponse.STATUS_ERROR, _listHistory.get( 0 ).getEvent( ).getStatus( ) );
    }

    @Test
    public void testNothingToSend( ) throws ReflectiveOperationException
    {
        _config.setActiveOngletAgent( false );

        assertTrue( process( null, ID_ALTERNATIVE_STATE ) );
        assertTrue( _listHistory.isEmpty( ) );
    }

    @Test
    public void testProviderManagerNotFound( ) throws ReflectiveOperationException
    {
        _config.setIdSpringProvider( ProviderManagerUtil.buildCompleteProviderId( "unknown", "provider" ) );

        assertFalse( process( null, ID_ALTERNATIVE_STATE ) );
        assertTrue( process( null, ID_NO_STATE ) );
    }

    @Test
    public void testProviderNotFound( ) throws ReflectiveOperationException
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
     * @throws ReflectiveOperationException if a field of the task cannot be set
     */
    private boolean process( NotifyGruResponse response, int nIdAlternativeState ) throws ReflectiveOperationException
    {
        State alternativeState = new State( );
        alternativeState.setId( nIdAlternativeState );

        Action action = new Action( );
        action.setAlternativeStateAfter( alternativeState );

        TaskNotifyGru task = new TaskNotifyGru( );
        task.setId( 1 );
        task.setAction( action );
        setField( task, "_notifyGruCacheService", new TestCacheService( _config ) );
        setField( task, "_notifyGruSenderService", new TestNotificationService( response, _listSent ) );
        setField( task, "_resourceHistoryService", stub( IResourceHistoryService.class, ( proxy, method, args ) -> new ResourceHistory( ) ) );
        setField( task, "_taskNotifyGruHistoryService", stub( INotifyGruHistoryService.class, ( proxy, method, args ) -> {
            _listHistory.add( (NotifyGruHistory) args [0] );
            return null;
        } ) );

        return task.processTaskWithResult( 1, "test", 1, null, Locale.FRENCH, null );
    }

    /**
     * Sets an injected field of the task.
     *
     * @param task the task
     * @param strField the name of the field
     * @param value the value
     * @throws ReflectiveOperationException if the field cannot be set
     */
    private static void setField( TaskNotifyGru task, String strField, Object value ) throws ReflectiveOperationException
    {
        Field field = TaskNotifyGru.class.getDeclaredField( strField );
        field.setAccessible( true );
        field.set( task, value );
    }

    /**
     * Builds a response without error nor warning.
     *
     * @param strStatus the status
     * @return the response
     */
    private static NotifyGruResponse response( String strStatus )
    {
        NotifyGruResponse response = new NotifyGruResponse( );
        response.setStatus( strStatus );

        return response;
    }

    /**
     * Builds a stub of an interface.
     *
     * @param <T> the interface
     * @param type the class of the interface
     * @param handler the behaviour of the methods
     * @return the stub
     */
    private static <T> T stub( Class<T> type, InvocationHandler handler )
    {
        return type.cast( Proxy.newProxyInstance( type.getClassLoader( ), new Class<?> [ ] {
                type
        }, handler ) );
    }

    /**
     * Cache giving a fixed configuration.
     */
    private static class TestCacheService extends NotifyGruCacheService
    {
        private final TaskNotifyGruConfig _config;

        TestCacheService( TaskNotifyGruConfig config )
        {
            _config = config;
        }

        @Override
        public TaskNotifyGruConfig getNotifyGruConfigFromCache( ITaskConfigService taskNotifyGruConfigService, int nidTask )
        {
            return _config;
        }
    }

    /**
     * Sender giving a fixed response, or throwing an exception if it has none.
     */
    private static class TestNotificationService extends NotificationService
    {
        private final NotifyGruResponse _response;
        private final List<Notification> _listSent;

        TestNotificationService( NotifyGruResponse response, List<Notification> listSent )
        {
            _response = response;
            _listSent = listSent;
        }

        @Override
        public NotifyGruResponse send( Notification notification )
        {
            _listSent.add( notification );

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
    @ApplicationScoped
    @Named( PROVIDER_MANAGER_ID )
    public static class TestProviderManager implements IProviderManager
    {
        @Override
        public String getId( )
        {
            return PROVIDER_MANAGER_ID;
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
