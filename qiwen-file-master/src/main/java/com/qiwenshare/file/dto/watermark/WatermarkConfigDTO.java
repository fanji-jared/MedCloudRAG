package com.qiwenshare.file.dto.watermark;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WatermarkConfigDTO {
    
    private Boolean enabled = true;
    
    private ContentConfig content = new ContentConfig();
    private StyleConfig style = new StyleConfig();
    private SecurityConfig security = new SecurityConfig();
    
    @Data
    public static class ContentConfig {
        private Boolean showUsername = true;
        private Boolean showUserId = true;
        private Boolean showTime = true;
        private Boolean showIp = true;
        private String customText = "";
    }
    
    @Data
    public static class StyleConfig {
        private Integer fontSize = 14;
        private String fontColor = "#000000";
        private Double opacity = 0.1;
        private Integer rotate = -20;
        private Integer gapX = 200;
        private Integer gapY = 150;
        
        @JsonProperty("zIndex")
        private Integer zIndex = 9999;
    }
    
    @Data
    public static class SecurityConfig {
        private Boolean antiDelete = true;
        private Integer updateTimeInterval = 1000;
    }
}
