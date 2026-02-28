package de.uni_bremen.cs.swp.bokerfi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.data.web.SortHandlerMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.lang.NonNull;

import java.util.List;

/**
 * Konfiguration für Spring Web MVC.
 * Erweitert die Standard-Konfiguration, z.B. für Argument-Resolver.
 */
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class WebConfig implements WebMvcConfigurer {

    /**
     * Fügt benutzerdefinierte Argument-Resolver hinzu.
     * Hier speziell für das Sortieren von DTO-Feldern.
     *
     * @param resolvers Liste der Resolver.
     */
    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) {
        SortHandlerMethodArgumentResolver sortResolver = new SortHandlerMethodArgumentResolver();
        // Map DTO sort property names to entity property paths
        // This fixes sorting for locationId, typeId etc.
        sortResolver.setPropertyDelimiter(".");
        resolvers.add(sortResolver);
    }

}
