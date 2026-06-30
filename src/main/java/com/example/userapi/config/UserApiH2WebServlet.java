package com.example.userapi.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.h2.server.web.ConnectionInfo;
import org.h2.server.web.JakartaWebServlet;
import org.h2.server.web.WebApp;
import org.h2.server.web.WebServer;

final class UserApiH2WebServlet extends JakartaWebServlet {

    private final String settingName;
    private final String driver;
    private final String url;
    private final String user;

    UserApiH2WebServlet(String settingName, String driver, String url, String user) {
        this.settingName = settingName;
        this.driver = driver;
        this.url = url;
        this.user = user;
    }

    @Override
    public void init() {
        super.init();
        registerSavedSetting();
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = resolvePath(request);
        registerSavedSetting();

        if (path.endsWith("login.jsp") && isBlank(request.getParameter("jsessionid"))) {
            response.sendRedirect("index.do?setting=" + settingName);
            return;
        }

        if (path.endsWith("login.jsp")) {
            populateLoginSession(request);
        }

        super.doGet(wrapConnectRequest(request, path), response);
    }

    private void registerSavedSetting() {
        try {
            WebServer server = getWebServer();

            Method getSettings = WebServer.class.getDeclaredMethod("getSettings");
            getSettings.setAccessible(true);
            getSettings.invoke(server);

            ConnectionInfo connectionInfo = new ConnectionInfo(
                    settingName + "|" + driver + "|" + url + "|" + user
            );

            Method updateSetting = WebServer.class.getDeclaredMethod("updateSetting", ConnectionInfo.class);
            updateSetting.setAccessible(true);
            updateSetting.invoke(server, connectionInfo);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to configure H2 console saved settings", ex);
        }
    }

    private void populateLoginSession(HttpServletRequest request) {
        try {
            WebServer server = getWebServer();
            String sessionId = request.getParameter("jsessionid");
            if (sessionId == null || sessionId.isBlank()) {
                return;
            }

            Method getSession = WebServer.class.getDeclaredMethod("getSession", String.class);
            getSession.setAccessible(true);
            Object session = getSession.invoke(server, sessionId);
            if (session == null) {
                return;
            }

            Properties attributes = toProperties(request);
            if (!attributes.containsKey("setting")) {
                String sessionSetting = getSessionValue(session, "setting");
                attributes.setProperty(
                        "setting",
                        isBlank(sessionSetting) ? settingName : sessionSetting
                );
            }

            Constructor<WebApp> webAppConstructor = WebApp.class.getDeclaredConstructor(WebServer.class);
            webAppConstructor.setAccessible(true);
            WebApp app = webAppConstructor.newInstance(server);

            Class<?> webSessionClass = Class.forName("org.h2.server.web.WebSession");
            Method setSession = WebApp.class.getDeclaredMethod("setSession", webSessionClass, Properties.class);
            setSession.setAccessible(true);
            setSession.invoke(app, session, attributes);

            Method index = WebApp.class.getDeclaredMethod("index");
            index.setAccessible(true);
            index.invoke(app);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to populate H2 console login form", ex);
        }
    }

    private HttpServletRequest wrapConnectRequest(HttpServletRequest request, String path) {
        if (!path.endsWith("login.do") && !path.endsWith("test.do")) {
            return request;
        }

        String selectedSetting = request.getParameter("setting");
        if (isBlank(selectedSetting)) {
            selectedSetting = request.getParameter("name");
        }
        if (isBlank(selectedSetting)) {
            selectedSetting = settingName;
        }

        // Generic presets use sample JDBC URLs (e.g. jdbc:h2:~/test) that do not exist in this
        // embedded app. Always connect Test/Connect to the Spring datasource so every saved
        // setting works against the running in-memory database.
        return new SavedSettingRequestWrapper(
                request,
                driver,
                url,
                user,
                selectedSetting
        );
    }

    private static Properties toProperties(HttpServletRequest request) {
        Properties attributes = new Properties();
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String name = parameterNames.nextElement();
            attributes.setProperty(name, request.getParameter(name));
        }
        return attributes;
    }

    private static String getSessionValue(Object session, String key) throws ReflectiveOperationException {
        Method get = session.getClass().getDeclaredMethod("get", String.class);
        get.setAccessible(true);
        Object value = get.invoke(session, key);
        return value == null ? null : value.toString();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String resolvePath(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || path.isBlank()) {
            path = request.getServletPath();
        }
        if (path == null) {
            return "";
        }
        return path;
    }

    private WebServer getWebServer() throws ReflectiveOperationException {
        Field serverField = JakartaWebServlet.class.getDeclaredField("server");
        serverField.setAccessible(true);
        return (WebServer) serverField.get(this);
    }

    private static final class SavedSettingRequestWrapper extends HttpServletRequestWrapper {

        private final Map<String, String[]> parameterOverrides;

        private SavedSettingRequestWrapper(
                HttpServletRequest request,
                String driver,
                String url,
                String user,
                String settingName
        ) {
            super(request);
            Map<String, String[]> overrides = new HashMap<>();
            overrides.put("driver", new String[] {driver});
            overrides.put("url", new String[] {url});
            overrides.put("user", new String[] {user});
            overrides.put("setting", new String[] {settingName});
            overrides.put("name", new String[] {settingName});
            this.parameterOverrides = Collections.unmodifiableMap(overrides);
        }

        @Override
        public String getParameter(String name) {
            String[] values = parameterOverrides.get(name);
            if (values != null && values.length > 0) {
                return values[0];
            }
            return super.getParameter(name);
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> merged = new HashMap<>(super.getParameterMap());
            merged.putAll(parameterOverrides);
            return Collections.unmodifiableMap(merged);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = parameterOverrides.get(name);
            if (values != null) {
                return values.clone();
            }
            return super.getParameterValues(name);
        }
    }
}
