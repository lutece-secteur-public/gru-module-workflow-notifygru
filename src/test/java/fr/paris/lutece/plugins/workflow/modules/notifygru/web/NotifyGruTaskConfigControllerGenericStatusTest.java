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
package fr.paris.lutece.plugins.workflow.modules.notifygru.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.grubusiness.business.web.rs.EnumGenericStatus;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflow.modules.notifygru.service.TaskNotifyGru;
import fr.paris.lutece.plugins.workflow.modules.notifygru.service.TaskNotifyGruConfigService;
import fr.paris.lutece.plugins.workflow.service.provider.ProviderManagerUtil;
import fr.paris.lutece.plugins.workflowcore.business.resource.ResourceHistory;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProvider;
import fr.paris.lutece.plugins.workflowcore.service.provider.IProviderManager;
import fr.paris.lutece.plugins.workflowcore.service.provider.ProviderDescription;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.portal.business.user.AdminUser;
import fr.paris.lutece.test.AdminUserUtils;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.literal.NamedLiteral;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The generic status of the demand is required by the main save of the task configuration only. The auxiliary actions of
 * the same form (add or remove a channel, save or cancel the advanced configuration) are sent without browser validation
 * (formnovalidate): they must accept an empty status, and keep the stored one. A task migrated from the former "closed
 * demand" checkbox left unchecked has no generic status (0).
 */
public class NotifyGruTaskConfigControllerGenericStatusTest extends LuteceTestCase
{
    private static final String PROVIDER_MANAGER_ID = "workflow-notifygru.genericStatusTestProviderManager";
    private static final String PROVIDER_ID = ProviderManagerUtil.buildCompleteProviderId( PROVIDER_MANAGER_ID, "provider" );
    private static final int ID_TASK = 987654;
    private static final int NO_STATUS = 0;
    private static final int CLOSED = EnumGenericStatus.CLOSED.getStatusId( );
    private static final int ONGOING = EnumGenericStatus.ONGOING.getStatusId( );

    private static final String PARAMETER_APPLY = "apply";
    private static final String PARAMETER_GENERIC_STATUS = "generic_status";

    private ITaskConfigService _configService;

    /**
     * Stores a configured task without generic status and with the agent channel active.
     */
    @BeforeEach
    public void storeConfig( )
    {
        _configService = CDI.current( ).select( ITaskConfigService.class, NamedLiteral.of( TaskNotifyGruConfigService.BEAN_SERVICE ) ).get( );
        _configService.remove( ID_TASK );
        storeConfigWithStatus( NO_STATUS );
    }

    @AfterEach
    public void removeConfig( )
    {
        _configService.remove( ID_TASK );
    }

    @Test
    public void testMainSaveRefusesEmptyStatus( )
    {
        MockHttpServletRequest request = requestWithAgentFields( );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        // the main save must refuse an empty generic status, even without browser validation
        assertNotNull( perform( request ) );
        assertEquals( NO_STATUS, storedStatus( ) );
    }

    @Test
    public void testMainSaveRefusesMissingStatus( )
    {
        assertNotNull( perform( requestWithAgentFields( ) ) );
        assertEquals( NO_STATUS, storedStatus( ) );
    }

    @Test
    public void testMainSaveRefusesUndefinedStatus( )
    {
        MockHttpServletRequest request = requestWithAgentFields( );
        request.addParameter( PARAMETER_GENERIC_STATUS, String.valueOf( EnumGenericStatus.UNDEFINED.getStatusId( ) ) );

        assertNotNull( perform( request ) );
        assertEquals( NO_STATUS, storedStatus( ) );
    }

    @Test
    public void testMainSaveRefusesEmptyStatusAndKeepsTheStoredOne( )
    {
        storeConfigWithStatus( CLOSED );
        MockHttpServletRequest request = requestWithAgentFields( );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        assertNotNull( perform( request ) );
        assertEquals( CLOSED, storedStatus( ) );
    }

    @Test
    public void testMainSaveStoresTheChosenStatus( )
    {
        MockHttpServletRequest request = requestWithAgentFields( );
        request.addParameter( PARAMETER_GENERIC_STATUS, String.valueOf( ONGOING ) );

        assertNull( perform( request ) );
        assertEquals( ONGOING, storedStatus( ) );
    }

    @Test
    public void testSaveAdvancedConfigAcceptsEmptyStatus( )
    {
        assertNull( perform( advancedConfigRequest( ) ) );
        assertEquals( NO_STATUS, storedStatus( ) );
    }

    @Test
    public void testSaveAdvancedConfigKeepsTheStoredStatus( )
    {
        storeConfigWithStatus( CLOSED );

        assertNull( perform( advancedConfigRequest( ) ) );
        assertEquals( CLOSED, storedStatus( ) );
    }

    @Test
    public void testCancelAdvancedConfigAcceptsEmptyStatus( )
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( PARAMETER_APPLY, "cancelAdvancedConfig" );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        assertNull( perform( request ) );
        assertEquals( NO_STATUS, storedStatus( ) );
    }

    @Test
    public void testAddNotificationConfigAcceptsEmptyStatus( )
    {
        storeConfigWithoutChannel( CLOSED );
        MockHttpServletRequest request = requestWithAgentFields( );
        request.addParameter( PARAMETER_APPLY, "AddNotificationConfig" );
        request.addParameter( "added_notification_config", "agent" );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        assertNull( perform( request ) );

        TaskNotifyGruConfig config = _configService.findByPrimaryKey( ID_TASK );
        assertTrue( config.isActiveOngletAgent( ) );
        assertEquals( CLOSED, config.getDemandStatus( ) );
    }

    @Test
    public void testRemoveNotificationConfigAcceptsEmptyStatus( )
    {
        storeConfigWithStatus( CLOSED );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( PARAMETER_APPLY, "RemoveNotificationConfig_agent" );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        assertNull( perform( request ) );

        TaskNotifyGruConfig config = _configService.findByPrimaryKey( ID_TASK );
        assertFalse( config.isActiveOngletAgent( ) );
        assertEquals( CLOSED, config.getDemandStatus( ) );
    }

    @Test
    public void testScreenWithoutStatusWarnsAndLetsTheAuxiliaryButtonsThrough( )
    {
        String strHtml = renderScreen( );

        assertTrue( strHtml.contains( "id=\"generic_status_missing\"" ), "warning shown for a task without generic status" );
        assertTrue( strHtml.contains( "required" ), "the list stays required for the main save" );
        assertFormNoValidate( strHtml, "AddNotificationConfig" );
        assertFormNoValidate( strHtml, "saveAdvancedConfig" );
        assertFormNoValidate( strHtml, "cancelAdvancedConfig" );
        assertFormNoValidate( strHtml, "RemoveNotificationConfig_agent" );
    }

    @Test
    public void testScreenWithStatusHasNoWarning( )
    {
        storeConfigWithStatus( CLOSED );

        String strHtml = renderScreen( );

        assertFalse( strHtml.contains( "generic_status_missing" ) );
    }

    private static String renderScreen( )
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), "WORKFLOW_MANAGEMENT" );

        return new NotifyGruTaskConfigController( task( ) ).buildView( request ).getHtml( );
    }

    private static void assertFormNoValidate( String strHtml, String strAction )
    {
        int nValue = strHtml.indexOf( "value=\"" + strAction + "\"" );
        assertTrue( nValue > 0, strAction + " button rendered" );

        int nStart = strHtml.lastIndexOf( "<button", nValue );
        int nEnd = strHtml.indexOf( '>', nValue );
        assertTrue( strHtml.substring( nStart, nEnd ).contains( "formnovalidate" ), strAction + " button must not be blocked by the required list" );
    }

    /**
     * Performs an action of the task configuration with a new controller, as the back office does for each request.
     *
     * @param request the request
     * @return the URL of the error page, or null
     */
    private static String perform( HttpServletRequest request )
    {
        return new NotifyGruTaskConfigController( task( ) ).performAction( request );
    }

    private static ITask task( )
    {
        TaskNotifyGru task = new TaskNotifyGru( );
        task.setId( ID_TASK );

        return task;
    }

    private static MockHttpServletRequest requestWithAgentFields( )
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( "message_agent", "message" );
        request.addParameter( "status_text_agent", "status" );

        return request;
    }

    private static MockHttpServletRequest advancedConfigRequest( )
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( PARAMETER_APPLY, "saveAdvancedConfig" );
        request.addParameter( "list_provider", PROVIDER_ID );
        request.addParameter( "crm_status_id", "1" );
        request.addParameter( PARAMETER_GENERIC_STATUS, "" );

        return request;
    }

    private int storedStatus( )
    {
        TaskNotifyGruConfig config = _configService.findByPrimaryKey( ID_TASK );

        return config.getDemandStatus( );
    }

    private void storeConfigWithStatus( int nStatus )
    {
        store( nStatus, true );
    }

    private void storeConfigWithoutChannel( int nStatus )
    {
        store( nStatus, false );
    }

    private void store( int nStatus, boolean bAgentActive )
    {
        _configService.remove( ID_TASK );

        TaskNotifyGruConfig config = new TaskNotifyGruConfig( );
        config.setIdTask( ID_TASK );
        config.setIdSpringProvider( PROVIDER_ID );
        config.setMarkerProviders( new ArrayList<>( ) );
        config.setDemandStatus( nStatus );
        config.setCrmStatusId( 1 );
        config.setActiveOngletAgent( bAgentActive );

        if ( bAgentActive )
        {
            config.setMessageAgent( "message" );
            config.setStatustextAgent( "status" );
        }

        _configService.create( config );
    }

    /**
     * Provider manager giving a provider without marker.
     */
    @ApplicationScoped
    @Named( PROVIDER_MANAGER_ID )
    public static class GenericStatusTestProviderManager implements IProviderManager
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
            return null;
        }
    }
}
