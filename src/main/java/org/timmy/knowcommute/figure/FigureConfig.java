package org.timmy.knowcommute.figure;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties({FigureProperties.class, FigureDebugProperties.class})
public class FigureConfig {

    FigureConfig(FigureProperties properties, FigureDebugProperties debugProperties) {
        if (properties.enabled() && (properties.model() == null || properties.model().isBlank())) {
            throw new IllegalStateException("readcast.figures.enabled=true requires READCAST_VISION_MODEL");
        }
        if (properties.enabled()) {
            log.info("Figure vision enabled: model={}, maxPerArticle={}",
                    properties.model(), properties.maxPerArticle());
        } else {
            log.info("Figure vision disabled: preserving caption and alt markup only");
        }
        if (debugProperties.enabled()) {
            log.info("Figure debug tracing: directory={} viewer={}",
                    java.nio.file.Path.of(debugProperties.directory()).toAbsolutePath(),
                    debugProperties.viewerEnabled() ? "/debug/figures" : "disabled");
        } else if (debugProperties.viewerEnabled()) {
            // The two switches are independent, and this pairing is the one that looks like a
            // bug in the viewer: it serves its page, lists nothing, and never writes a trace.
            log.warn("Figure debug viewer is on at /debug/figures but tracing is off, so it will "
                    + "list nothing: set READCAST_FIGURE_DEBUG_DIR to a writable directory");
        } else {
            log.info("Figure debug tracing disabled");
        }
        if (debugProperties.viewerEnabled()
                && (debugProperties.viewerToken() == null || debugProperties.viewerToken().isBlank())) {
            log.warn("Figure debug viewer has no token: /debug/figures serves article images and "
                    + "vision prompts to anyone who can reach this host");
        }
    }
}
