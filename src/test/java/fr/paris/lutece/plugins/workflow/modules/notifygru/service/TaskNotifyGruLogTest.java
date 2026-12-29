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

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.notification.NotifyGruResponse;
import fr.paris.lutece.plugins.librarynotifygru.exception.NotifyGruException;
import fr.paris.lutece.plugins.librarynotifygru.services.NotificationService;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflowcore.business.action.Action;
import fr.paris.lutece.plugins.workflowcore.business.resource.ResourceHistory;
import fr.paris.lutece.plugins.workflowcore.business.state.State;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProviderManager;
import fr.paris.lutece.plugins.workflowcore.service.provider.ProviderDescription;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.util.httpaccess.InvalidResponseStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The error of a refused notification is written without the answer of the service, that may hold the data of a user
 */
public class TaskNotifyGruLogTest extends LuteceTestCase
{
    private static final String MARKER = "junit-secret-marker";
    private static final int TASK_ID = 987654;
    private static final int RESOURCE_HISTORY_ID = 4321;

    private final List<String> _listLines = Collections.synchronizedList( new ArrayList<>( ) );
    private int _nHistories;

    @Test
    public void testRefusedNotification( ) throws Exception
    {
        for ( int nStatus : new int [ ] { 400, 500 } )
        {
            String strLine = process( new NotifyGruException( "refused " + MARKER, new InvalidResponseStatus( "status " + nStatus + " " + MARKER, nStatus, MARKER, null ) ) );
            assertFalse( strLine.contains( MARKER ), strLine );
            assertTrue( strLine.contains( InvalidResponseStatus.class.getSimpleName( ) ), strLine );
        }
    }

    @Test
    public void testUnreadableAnswer( ) throws Exception
    {
        String strLine = process( new NotifyGruException( "unreadable", new IOException( "Unrecognized token '" + MARKER + "'" ) ) );
        assertFalse( strLine.contains( MARKER ), strLine );
        assertTrue( strLine.contains( "IOException" ), strLine );
    }

    @Test
    public void testOtherErrorKeepsItsStackTrace( ) throws Exception
    {
        String strLine = process( new IllegalStateException( MARKER ) );
        assertFalse( strLine.contains( MARKER ), strLine );
        assertTrue( strLine.contains( "IllegalStateException" ), strLine );
        assertTrue( strLine.contains( "\tat " ), strLine );
    }

    /**
     * Executes the task with a service that fails
     *
     * @param error
     *            the error of the service
     * @return what is written
     */
    private String process( RuntimeException error ) throws Exception
    {
        TaskNotifyGruConfig config = new TaskNotifyGruConfig( );
        config.setIdSpringProvider( JunitProviderManager.NAME );
        config.setMarkerProviders( new ArrayList<>( ) );
        config.setActiveOngletAgent( true );
        config.setStatustextAgent( "status" );
        config.setMessageAgent( "message" );

        TaskNotifyGru task = CDI.current( ).select( TaskNotifyGru.class ).get( );
        task.setId( TASK_ID );
        Action action = new Action( );
        action.setAlternativeStateAfter( new State( ) );
        task.setAction( action );
        set( task, "_taskNotifyGruConfigService", ( proxy, method, args ) -> method.getName( ).equals( "findByPrimaryKey" ) ? config : null );
        set( task, "_resourceHistoryService", ( proxy, method, args ) -> method.getName( ).equals( "findByPrimaryKey" ) ? new ResourceHistory( ) : null );
        set( task, "_taskNotifyGruHistoryService", ( proxy, method, args ) -> {
            _nHistories++;
            return null;
        } );
        field( "_notifyGruSenderService" ).set( task, new NotificationService( )
        {
            @Override
            public NotifyGruResponse send( Notification notification )
            {
                throw error;
            }
        } );

        AbstractAppender appender = new AbstractAppender( "junit", null, null, true, Property.EMPTY_ARRAY )
        {
            @Override
            public void append( LogEvent event )
            {
                _listLines.add( event.getMessage( ).getFormattedMessage( )
                        + ( event.getThrown( ) == null ? "" : ExceptionUtils.getStackTrace( event.getThrown( ) ) ) );
            }
        };
        appender.start( );
        Logger logger = (Logger) LogManager.getLogger( TaskNotifyGru.class );
        logger.addAppender( appender );
        _listLines.clear( );
        _nHistories = 0;

        try
        {
            task.processTaskWithResult( 1, "junit", RESOURCE_HISTORY_ID, null, Locale.FRENCH, null );
        }
        finally
        {
            logger.removeAppender( appender );
        }

        // one line for each resource; the stack is a second line, written the first time and then counted
        assertEquals( 1, _listLines.stream( ).filter( s -> s.startsWith( "Unable to send the notification" ) ).count( ), _listLines.toString( ) );
        assertTrue( _listLines.size( ) <= 2, _listLines.toString( ) );
        assertEquals( 1, _nHistories );
        assertTrue( _listLines.get( 0 ).contains( "task " + TASK_ID + ", resource history " + RESOURCE_HISTORY_ID ), _listLines.get( 0 ) );

        return String.join( "\n", _listLines );
    }

    private static Field field( String strName ) throws NoSuchFieldException
    {
        Field field = TaskNotifyGru.class.getDeclaredField( strName );
        field.setAccessible( true );

        return field;
    }

    private static void set( TaskNotifyGru task, String strName, InvocationHandler handler ) throws ReflectiveOperationException
    {
        Field field = field( strName );
        field.set( task, proxy( field.getType( ), handler ) );
    }

    private static Object proxy( Class<?> type, InvocationHandler handler )
    {
        return Proxy.newProxyInstance( type.getClassLoader( ), new Class<?> [ ] { type }, handler );
    }

    /**
     * Provider of a demand without data
     */
    @ApplicationScoped
    @Named( JunitProviderManager.NAME )
    public static class JunitProviderManager implements IProviderManager
    {
        static final String NAME = "junitNotifyGruLogProviderManager";

        @Override
        public Collection<ProviderDescription> getAllProviderDescriptions( ITask task )
        {
            return List.of( );
        }

        @Override
        public ProviderDescription getProviderDescription( String strProviderId )
        {
            return null;
        }

        @Override
        public IProvider createProvider( String strProviderId, ResourceHistory resourceHistory, HttpServletRequest request )
        {
            return (IProvider) proxy( IProvider.class, ( proxy, method, args ) -> method.getReturnType( ) == String.class ? "1" : List.of( ) );
        }

        @Override
        public String getId( )
        {
            return NAME;
        }
    }
}
