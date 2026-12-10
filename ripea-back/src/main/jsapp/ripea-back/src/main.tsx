import React from 'react';
import ReactDOM from 'react-dom/client';
import dayjs from 'dayjs';
import duration from 'dayjs/plugin/duration';
import { BrowserRouter } from 'react-router-dom';
import { LicenseInfo } from '@mui/x-license';
import App from './App.tsx'
import i18n from './i18n/i18n';
import {
    envVar,
    ResourceApiProvider
} from 'reactlib';
import {SessionStorageProvider} from "./components/SessionStorageContext.tsx";
import {RipeaAuthProvider} from "./components/RipeaAuthProvider.tsx";
import SseProvider from "./components/SseClient.tsx";
import {ThemeUserProvider} from "./components/ThemeUserProvider.tsx";
import { PreBaseAppProvider } from './components/PreBaseAppProvider.tsx';
import { instalarDeteccioSenseSessio } from './components/sessioCaducada.tsx';

dayjs.extend(duration);

export const envVars = {
    VITE_API_URL: import.meta.env.VITE_API_URL,
    VITE_API_PUBLIC_URL: import.meta.env.VITE_API_PUBLIC_URL,
    VITE_API_BASE_URL: import.meta.env.VITE_API_BASE_URL,
    VITE_API_SUFFIX: import.meta.env.VITE_API_SUFFIX,
    VITE_AUTH_KEYCLOAK_URL: import.meta.env.VITE_AUTH_KEYCLOAK_URL,
    VITE_AUTH_KEYCLOAK_REALM: import.meta.env.VITE_AUTH_KEYCLOAK_REALM,
    VITE_AUTH_KEYCLOAK_CLIENTID: import.meta.env.VITE_AUTH_KEYCLOAK_CLIENTID,
    VITE_MLK: import.meta.env.VITE_MLK,
}

LicenseInfo.setLicenseKey(envVar('VITE_MLK', envVars));

// const getAuthConfig = () => ({
//     url: envVar('VITE_AUTH_KEYCLOAK_URL', envVars),
//     realm: envVar('VITE_AUTH_KEYCLOAK_REALM', envVars),
//     clientId: envVar('VITE_AUTH_KEYCLOAK_CLIENTID', envVars),
// });

const toAbsoluteUrl = (url: string) =>
    url.startsWith('/') ? window.location.origin + url : url;

const getEnvApiUrl = () => {
    const envApiPublicUrl = envVar('VITE_API_PUBLIC_URL', envVars);
    const envApiUrl = envVar('VITE_API_URL', envVars);
    if (envApiPublicUrl || envApiUrl) {
        return toAbsoluteUrl(envApiPublicUrl ?? envApiUrl);
    } else {
        const envApiBaseUrl = envVar('VITE_API_BASE_URL', envVars);
        const envApiSuffix = envVar('VITE_API_SUFFIX', envVars) ?? '/api';
        if (envApiBaseUrl) {
            return toAbsoluteUrl(envApiBaseUrl + envApiSuffix);
        } else {
            return window.location.origin + envApiSuffix;
        }
    }
}

const apiUrl = getEnvApiUrl();
// Abans de la primera crida a l'API: un 401 vol dir que s'ha perdut la sessió del servidor
instalarDeteccioSenseSessio(apiUrl);

ReactDOM.createRoot(document.getElementById('root')!).render(
    <React.StrictMode>
        {/*<AuthProvider config={getAuthConfig()} mandatory everetAuthPatch>*/}
        {/* defaultLanguage: la primera càrrega de l'índex de l'API ja surt amb l'idioma de la interfície; sense,
            sortia sense Accept-Language i en fixar-lo BaseApp es tornaven a demanar l'índex i totes les arrels */}
        <ResourceApiProvider apiUrl={apiUrl} userSessionActive defaultLanguage={i18n.language}>
            <SessionStorageProvider>
                <RipeaAuthProvider>
                    <PreBaseAppProvider>
                        <SseProvider>
                            <ThemeUserProvider>
                                {/*<CssBaseline />*/}
                                <BrowserRouter basename={import.meta.env.BASE_URL}>
                                    <App />
                                </BrowserRouter>
                            </ThemeUserProvider>
                        </SseProvider>
                    </PreBaseAppProvider>
                </RipeaAuthProvider>
            </SessionStorageProvider>
        </ResourceApiProvider>
        {/*</AuthProvider>*/}
    </React.StrictMode>,
);
