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
package fr.paris.lutece.plugins.workflow.modules.notifygru.service.cache;

import fr.paris.lutece.portal.service.util.RepeatedErrorLog;
import fr.paris.lutece.plugins.workflow.modules.notifygru.business.TaskNotifyGruConfig;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.portal.service.cache.AbstractCacheableService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * The Class NotifyGruCacheService.
 */
@ApplicationScoped
public class NotifyGruCacheService extends AbstractCacheableService<String, TaskNotifyGruConfig>
{
    private static final Logger LOGGER = LogManager.getLogger( );
    private static final RepeatedErrorLog CACHE_ERRORS = new RepeatedErrorLog( LOGGER );
    /** The Constant CACHE_NAME. */
    private static final String CACHE_NAME = "workflow.notifyGruConfigCacheService";

    @PostConstruct
    public void init( )
    {
    	initCache( CACHE_NAME, String.class, TaskNotifyGruConfig.class );
    }

    /*
     * (non-Javadoc)
     * 
     * @see fr.paris.lutece.portal.service.util.LuteceService#getName()
     */
    @Override
    public String getName( )
    {
        return CACHE_NAME;
    }

    /**
     * Gets the notify gru config from cache.
     *
     * @param taskNotifyGruConfigService
     *            the task notify gru config service
     * @param nidTask
     *            the nid task
     * @return the notify gru config from cache
     */
    public TaskNotifyGruConfig getNotifyGruConfigFromCache( ITaskConfigService taskNotifyGruConfigService, int nidTask )
    {
        // get and put are safe on a disabled cache (a read misses, a write is ignored)
        String strCacheKey = getCacheKey( nidTask );
        TaskNotifyGruConfig config = null;
        try
        {
            config = get( strCacheKey );
        }
        catch( RuntimeException e )
        {
            CACHE_ERRORS.error( "get", "The configuration of a notification task cannot be read in the cache, the database is used", e );
        }

        if ( config == null )
        {
            config = loadConfigFromService( taskNotifyGruConfigService, nidTask );
            try
            {
                put( strCacheKey, config );
            }
            catch( RuntimeException e )
            {
                CACHE_ERRORS.error( "put", "The configuration of a notification task cannot be kept in the cache, it is read in the database", e );
            }
        }

        return config;
    }

    /**
     * Removes the gru config from cache.
     *
     * @param nidTask
     *            the nid task
     */
    public void removeGruConfigFromCache( int nidTask )
    {
        // No test of the status: a cache disabled on this instance still forwards the removal to the cache shared
        // with the other instances (the core keeps it open for that)
        try
        {
            remove( getCacheKey( nidTask ) );
        }
        catch( RuntimeException e )
        {
            CACHE_ERRORS.error( "remove", "The configuration of the task " + nidTask + " cannot be removed from the cache, the other instances may keep a stale value", e );
        }
    }

    /**
     * Gets the cache key.
     *
     * @param nidTask
     *            the nid task
     * @return the cache key
     */
    private String getCacheKey( int nidTask )
    {
        StringBuilder sbKey = new StringBuilder( );
        sbKey.append( "[WORKFLOWNOTIFYGRU-" ).append( nidTask ).append( "-CACHE]" );

        return sbKey.toString( );
    }

    
    /**
     * Loads configuration from service or creates an empty configuration if not found
     * 
     * @param taskNotifyGruConfigService
     *            the service to load configuration from
     * @param nidTask
     *            the task identifier
     * @return TaskNotifyGruConfig instance, never null
     */
    private TaskNotifyGruConfig loadConfigFromService( ITaskConfigService taskNotifyGruConfigService, int nidTask ) 
    {
        TaskNotifyGruConfig config = taskNotifyGruConfigService.findByPrimaryKey( nidTask );
        return config != null ? config : new TaskNotifyGruConfig( );
    }
}
