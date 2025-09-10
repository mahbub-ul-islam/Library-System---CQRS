package org.example.membership_service.configuration;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.AnyTypePermission;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Created by  : Mahbub
 * Date        : 8/31/2025
 * Project     : product-service
 * File        : AxonConfig
 */

@Configuration
public class AxonConfig {

    @Bean
    public XStream xStream() {
//        XStream xStream = new XStream();

        // Allow ALL your domain classes
//        xStream.allowTypesByWildcard(new String[]{
//                "*.example.**",      // ← This allows ANY package ending with ".example."
//                "java.**",           // Java standard classes
//                "com.thoughtworks.xstream.**"  // XStream itself
//        });
//
//        return xStream;

        XStream xStream = new XStream();
        xStream.addPermission(AnyTypePermission.ANY);  // ⚠️ UNSAFE - development only
        return xStream;
    }
}
