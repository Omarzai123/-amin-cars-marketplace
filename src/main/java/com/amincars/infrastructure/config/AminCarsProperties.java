package com.amincars.infrastructure.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "amincars")
public class AminCarsProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Listing listing = new Listing();
    private final Verification verification = new Verification();
    private final Storage storage = new Storage();
    private final Admin admin = new Admin();
    private final RateLimit rateLimit = new RateLimit();
    private final Twilio twilio = new Twilio();
    private final Security security = new Security();

    public Jwt getJwt() {
        return jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public Listing getListing() {
        return listing;
    }

    public Verification getVerification() {
        return verification;
    }

    public Storage getStorage() {
        return storage;
    }

    public Admin getAdmin() {
        return admin;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public Twilio getTwilio() {
        return twilio;
    }

    public Security getSecurity() {
        return security;
    }

    public static class Jwt {
        private String secret = "";
        private Duration accessTokenTtl = Duration.ofMinutes(15);
        private Duration refreshTokenTtl = Duration.ofDays(14);

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public Duration getAccessTokenTtl() {
            return accessTokenTtl;
        }

        public void setAccessTokenTtl(Duration accessTokenTtl) {
            this.accessTokenTtl = accessTokenTtl;
        }

        public Duration getRefreshTokenTtl() {
            return refreshTokenTtl;
        }

        public void setRefreshTokenTtl(Duration refreshTokenTtl) {
            this.refreshTokenTtl = refreshTokenTtl;
        }
    }

    public static class Cors {
        private String allowedOrigins = "http://localhost:3000";

        public String getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(String allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Listing {
        private Duration defaultTtl = Duration.ofDays(30);
        private boolean moderationEnabled;
        private int maxImages = 20;
        private int maxVideos = 3;
        private long maxImageBytes = 10 * 1024 * 1024;
        private long maxVideoBytes = 100 * 1024 * 1024;

        public Duration getDefaultTtl() {
            return defaultTtl;
        }

        public void setDefaultTtl(Duration defaultTtl) {
            this.defaultTtl = defaultTtl;
        }

        public boolean isModerationEnabled() {
            return moderationEnabled;
        }

        public void setModerationEnabled(boolean moderationEnabled) {
            this.moderationEnabled = moderationEnabled;
        }

        public int getMaxImages() {
            return maxImages;
        }

        public void setMaxImages(int maxImages) {
            this.maxImages = maxImages;
        }

        public int getMaxVideos() {
            return maxVideos;
        }

        public void setMaxVideos(int maxVideos) {
            this.maxVideos = maxVideos;
        }

        public long getMaxImageBytes() {
            return maxImageBytes;
        }

        public void setMaxImageBytes(long maxImageBytes) {
            this.maxImageBytes = maxImageBytes;
        }

        public long getMaxVideoBytes() {
            return maxVideoBytes;
        }

        public void setMaxVideoBytes(long maxVideoBytes) {
            this.maxVideoBytes = maxVideoBytes;
        }
    }

    public static class Verification {
        private Duration codeTtl = Duration.ofMinutes(15);
        private boolean logCodes;
        private boolean failClosed = true;

        public Duration getCodeTtl() {
            return codeTtl;
        }

        public void setCodeTtl(Duration codeTtl) {
            this.codeTtl = codeTtl;
        }

        public boolean isLogCodes() {
            return logCodes;
        }

        public void setLogCodes(boolean logCodes) {
            this.logCodes = logCodes;
        }

        public boolean isFailClosed() {
            return failClosed;
        }

        public void setFailClosed(boolean failClosed) {
            this.failClosed = failClosed;
        }
    }

    public static class Storage {
        private String provider = "local";
        private String localDirectory = "./data/media";
        private String publicBaseUrl = "http://localhost:8080/api/v1/media";
        private String s3Bucket = "";
        private String s3Region = "us-east-1";
        private String s3Endpoint = "";

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getLocalDirectory() {
            return localDirectory;
        }

        public void setLocalDirectory(String localDirectory) {
            this.localDirectory = localDirectory;
        }

        public String getPublicBaseUrl() {
            return publicBaseUrl;
        }

        public void setPublicBaseUrl(String publicBaseUrl) {
            this.publicBaseUrl = publicBaseUrl;
        }

        public String getS3Bucket() {
            return s3Bucket;
        }

        public void setS3Bucket(String s3Bucket) {
            this.s3Bucket = s3Bucket;
        }

        public String getS3Region() {
            return s3Region;
        }

        public void setS3Region(String s3Region) {
            this.s3Region = s3Region;
        }

        public String getS3Endpoint() {
            return s3Endpoint;
        }

        public void setS3Endpoint(String s3Endpoint) {
            this.s3Endpoint = s3Endpoint;
        }
    }

    public static class Admin {
        private String bootstrapEmail = "admin@amincars.local";
        private String bootstrapPassword = "";

        public String getBootstrapEmail() {
            return bootstrapEmail;
        }

        public void setBootstrapEmail(String bootstrapEmail) {
            this.bootstrapEmail = bootstrapEmail;
        }

        public String getBootstrapPassword() {
            return bootstrapPassword;
        }

        public void setBootstrapPassword(String bootstrapPassword) {
            this.bootstrapPassword = bootstrapPassword;
        }
    }

    public static class RateLimit {
        private final Auth auth = new Auth();
        private final Api api = new Api();
        private final Admin admin = new Admin();

        public Auth getAuth() {
            return auth;
        }

        public Api getApi() {
            return api;
        }

        public Admin getAdmin() {
            return admin;
        }

        public interface Policy {
            int getRequests();
            int getDurationMinutes();
        }

        public static class Auth implements Policy {
            private int requests = 5;
            private int durationMinutes = 15;

            public int getRequests() {
                return requests;
            }

            public void setRequests(int requests) {
                this.requests = requests;
            }

            public int getDurationMinutes() {
                return durationMinutes;
            }

            public void setDurationMinutes(int durationMinutes) {
                this.durationMinutes = durationMinutes;
            }
        }

        public static class Api implements Policy {
            private int requests = 100;
            private int durationMinutes = 1;

            public int getRequests() {
                return requests;
            }

            public void setRequests(int requests) {
                this.requests = requests;
            }

            public int getDurationMinutes() {
                return durationMinutes;
            }

            public void setDurationMinutes(int durationMinutes) {
                this.durationMinutes = durationMinutes;
            }
        }

public static class Admin implements Policy {
            private int requests = 50;
            private int durationMinutes = 1;

            public int getRequests() {
                return requests;
            }

            public void setRequests(int requests) {
                this.requests = requests;
            }

            public int getDurationMinutes() {
                return durationMinutes;
            }

            public void setDurationMinutes(int durationMinutes) {
                this.durationMinutes = durationMinutes;
            }
        }
    }

    public static class Twilio {
        private String accountSid = "";
        private String authToken = "";
        private String fromNumber = "";

        public String getAccountSid() {
            return accountSid;
        }

        public void setAccountSid(String accountSid) {
            this.accountSid = accountSid;
        }

        public String getAuthToken() {
            return authToken;
        }

        public void setAuthToken(String authToken) {
            this.authToken = authToken;
        }

        public String getFromNumber() {
            return fromNumber;
        }

        public void setFromNumber(String fromNumber) {
            this.fromNumber = fromNumber;
        }
    }

    public static class Security {
        private final Cors cors = new Cors();

        public Cors getCors() {
            return cors;
        }

        public static class Cors {
            private String allowedOrigins = "http://localhost:3000,http://localhost:5173";
            private String allowedMethods = "GET,POST,PUT,PATCH,DELETE,OPTIONS";
            private String allowedHeaders = "*";
            private boolean allowCredentials = true;
            private long maxAge = 3600;

            public String getAllowedOrigins() {
                return allowedOrigins;
            }

            public void setAllowedOrigins(String allowedOrigins) {
                this.allowedOrigins = allowedOrigins;
            }

            public String getAllowedMethods() {
                return allowedMethods;
            }

            public void setAllowedMethods(String allowedMethods) {
                this.allowedMethods = allowedMethods;
            }

            public String getAllowedHeaders() {
                return allowedHeaders;
            }

            public void setAllowedHeaders(String allowedHeaders) {
                this.allowedHeaders = allowedHeaders;
            }

            public boolean isAllowCredentials() {
                return allowCredentials;
            }

            public void setAllowCredentials(boolean allowCredentials) {
                this.allowCredentials = allowCredentials;
            }

            public long getMaxAge() {
                return maxAge;
            }

            public void setMaxAge(long maxAge) {
                this.maxAge = maxAge;
            }
        }
    }
}
