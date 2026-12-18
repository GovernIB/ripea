import React from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Typography from '@mui/material/Typography';
import '../i18n/i18n';

/**
 * Recuperació de la interfície REACT quan es perd la sessió del servidor.
 *
 * Les crides a l'API s'autentiquen amb la galeta de sessió. Si l'adaptador de Keycloak no pot
 * renovar el token (p. ex. una altra aplicació amb el mateix client ha invalidat el refresh token),
 * la sessió queda sense autenticar i l'API respon amb un 401 (JBossWebSecurityConfig). Llavors
 * n'hi ha prou amb recarregar la pàgina: la navegació passa pel login del contenidor i, si la
 * sessió de Keycloak encara és viva, torna a la mateixa URL sense demanar la contrasenya.
 *
 * Es recarrega una sola vegada: si després de la recàrrega la sessió continua sense arribar
 * (veure INICI_SESSIO_MARGE_MS) es mostra la pantalla de sessió caducada, per no entrar en bucle.
 *
 * La sessió no es comprova periòdicament: cada consulta allargaria la sessió HTTP i una sessió
 * inactiva no arribaria mai a caducar. Es comprova amb una crida lleugera (URL_COMPROVACIO_SESSIO) només
 * quan l'usuari és present i fa més d'INTERVAL_COMPROVACIO_MS que no hi ha cap resposta correcta de l'API:
 * - Amb l'activitat (clic o tecla): manté viva la sessió de qui escriu molta estona en un formulari sense
 *   fer cap altra crida, perquè en desar no la trobi caducada i perdi el que ha escrit.
 * - En tornar a la pestanya: si la sessió ha caducat, es recarrega en aquell moment, abans que l'usuari
 *   faci res.
 * A més, es detecta amb els 401 de les crides que ja es fan i quan cau la connexió SSE.
 *
 * Mentre es canvia el codi de l'usuari, el servidor n'invalida la sessió i respon les crides a l'API amb un
 * 403 i el codi USUARI_CANVI_CODI (SessioInterceptor): llavors es porta l'usuari a la pàgina pública que ho
 * explica, des d'on pot tornar a entrar quan hagi acabat.
 */

/**
 * Marca (sessionStorage) del darrer intent de recuperar la sessió. Si en tornar la sessió encara
 * no hi és, no es torna a intentar i es mostra la pantalla de sessió caducada.
 */
const INICI_SESSIO_KEY = 'ripea.sessioCaducada.intent';
const INICI_SESSIO_MARGE_MS = 60000;

/** Crida lleugera que només comprova la sessió (UsuariResourceController.comprovarSessio): respon 204. */
const URL_COMPROVACIO_SESSIO = '/usuari/actual/sessio';
/**
 * Temps mínim sense cap resposta correcta de l'API (ni cap comprovació) per tornar a comprovar la sessió
 * amb l'activitat de l'usuari o en tornar a la pestanya. Qualsevol crida a l'API ja allarga la sessió: amb
 * una de recent, la sessió no pot haver caducat per inactivitat i no cal fer-ne cap més.
 */
const INTERVAL_COMPROVACIO_MS = 60000;
/** Esdeveniments que indiquen que l'usuari és present. */
const ESDEVENIMENTS_ACTIVITAT = ['pointerdown', 'keydown'] as const;

/** Codi del 403 de l'API mentre es canvia el codi de l'usuari (SessioInterceptor). */
const CODI_USUARI_CANVI_CODI = 'USUARI_CANVI_CODI';
/** Pàgina pública de la interfície clàssica que ho explica (SessioHelper.URL_USUARI_CANVI_CODI). */
const URL_USUARI_CANVI_CODI = 'public/usuariCanviCodi';

let apiBaseUrl: string | undefined;
let fetchOriginal: typeof window.fetch | undefined;
let recarregant = false;
let caducada = false;
let redirigintCanviCodi = false;
/** Darrera vegada (ms) que l'API ha respost correctament o que s'ha començat una comprovació de la sessió. */
let darreraActivitatServidor = 0;
let comprovant = false;
const subscriptors = new Set<() => void>();

const registrarActivitatServidor = () => {
    darreraActivitatServidor = Date.now();
};

const llegirMarcaIniciSessio = (): number => {
    try {
        return Number(sessionStorage.getItem(INICI_SESSIO_KEY)) || 0;
    } catch {
        return 0;
    }
};

const escriureMarcaIniciSessio = (valor?: number) => {
    try {
        if (valor == null) {
            sessionStorage.removeItem(INICI_SESSIO_KEY);
        } else {
            sessionStorage.setItem(INICI_SESSIO_KEY, String(valor));
        }
    } catch {
        // Sense sessionStorage no hi ha protecció contra el bucle, però la recàrrega funciona.
    }
};

const esUrlApi = (url?: string) => {
    if (!apiBaseUrl || !url) {
        return false;
    }
    try {
        return new URL(url, window.location.href).href.startsWith(apiBaseUrl);
    } catch {
        return false;
    }
};

const getUrlPeticio = (input: RequestInfo | URL): string =>
    typeof input === 'string' ? input : input instanceof URL ? input.href : input.url;

/** Recarrega la pàgina per tornar a passar pel login del contenidor. */
export const iniciarSessio = () => {
    recarregant = true;
    escriureMarcaIniciSessio(Date.now());
    window.location.reload();
};

/** S'ha de cridar quan una crida a l'API respon que no hi ha sessió. */
export const gestionarSenseSessio = () => {
    if (recarregant || caducada) {
        return;
    }
    if (Date.now() - llegirMarcaIniciSessio() < INICI_SESSIO_MARGE_MS) {
        caducada = true;
        subscriptors.forEach((s) => s());
    } else {
        iniciarSessio();
    }
};

const esCanviCodi = (data: any) => data?.code === CODI_USUARI_CANVI_CODI;

/** Porta l'usuari a la pàgina que explica que se li està canviant el codi. */
const gestionarCanviCodi = () => {
    if (redirigintCanviCodi || !apiBaseUrl) {
        return;
    }
    redirigintCanviCodi = true;
    window.location.href = apiBaseUrl.replace(/\/api$/, '') + '/' + URL_USUARI_CANVI_CODI;
};

/** S'ha de cridar quan s'ha obtingut l'usuari de la sessió: la recuperació ha anat bé. */
export const sessioRecuperada = () => escriureMarcaIniciSessio(undefined);

/**
 * Comprova si la sessió continua viva (quan cau la connexió SSE, que no informa del codi d'estat, i
 * amb l'activitat de l'usuari o en tornar a la pestanya). Retorna false si no hi ha sessió, i llavors
 * ja n'ha iniciat la recuperació. Un error de xarxa o del servidor no vol dir que la sessió hagi
 * caducat: es retorna true.
 */
export const comprovarSessio = async (): Promise<boolean> => {
    if (!apiBaseUrl || !fetchOriginal) {
        return true;
    }
    try {
        // fetch original: el 401 es gestiona aquí, no cal que el torni a gestionar l'interceptor
        const response = await fetchOriginal(apiBaseUrl + URL_COMPROVACIO_SESSIO, {
            credentials: 'include',
            redirect: 'manual',
            cache: 'no-store',
            headers: { Accept: 'application/json' },
        });
        if (response.ok) {
            registrarActivitatServidor();
        }
        if (response.type === 'opaqueredirect' || response.status === 401) {
            gestionarSenseSessio();
            return false;
        }
        if (response.status === 403 && esCanviCodi(await response.json().catch(() => null))) {
            gestionarCanviCodi();
            return false;
        }
        return true;
    } catch {
        return true;
    }
};

/**
 * Comprova la sessió si l'usuari és present (activitat o pestanya visible) i fa més
 * d'INTERVAL_COMPROVACIO_MS que l'API no ha respost correctament ni s'ha fet cap comprovació.
 */
const comprovarSessioSiCal = () => {
    if (comprovant || recarregant || caducada || redirigintCanviCodi) {
        return;
    }
    if (Date.now() - darreraActivitatServidor < INTERVAL_COMPROVACIO_MS) {
        return;
    }
    comprovant = true;
    // Es compta des de l'inici: si la comprovació falla per un error de xarxa, no es repeteix a cada tecla
    registrarActivitatServidor();
    comprovarSessio().finally(() => {
        comprovant = false;
    });
};

const onVisibilitat = () => {
    if (document.visibilityState === 'visible') {
        comprovarSessioSiCal();
    }
};

/**
 * Intercepta els 401 (i els 403 de canvi de codi) de les crides a l'API, tant les d'axios (Session.tsx i altres) com les de
 * fetch (el client Ketting del ResourceApiProvider de reactlib, que no exposa cap callback
 * d'error), i hi anota les respostes correctes. Instal·la també la comprovació de la sessió amb
 * l'activitat de l'usuari i en tornar a la pestanya. Només s'instal·la una vegada.
 */
export const instalarDeteccioSenseSessio = (apiUrl: string) => {
    if (fetchOriginal) {
        return;
    }
    apiBaseUrl = new URL(apiUrl, window.location.href).href.replace(/\/+$/, '');
    // La pàgina s'acaba de servir amb la sessió: no cal comprovar-la fins d'aquí a un interval
    registrarActivitatServidor();
    const original = window.fetch.bind(window);
    fetchOriginal = original;
    window.fetch = async (input: RequestInfo | URL, init?: RequestInit) => {
        const response = await original(input, init);
        if (!esUrlApi(getUrlPeticio(input))) {
            return response;
        }
        if (response.ok) {
            registrarActivitatServidor();
        } else if (response.status === 401) {
            gestionarSenseSessio();
        } else if (response.status === 403) {
            // Es llegeix una còpia: el cos de la resposta el continua llegint qui ha fet la crida
            response.clone().json()
                .then((data) => esCanviCodi(data) && gestionarCanviCodi())
                .catch(() => undefined);
        }
        return response;
    };
    axios.interceptors.response.use((response) => {
        if (response.status >= 200 && response.status < 300 && esUrlApi(axios.getUri(response.config))) {
            registrarActivitatServidor();
        }
        return response;
    }, (error) => {
        if (error?.response?.status === 401 && error?.config && esUrlApi(axios.getUri(error.config))) {
            gestionarSenseSessio();
        } else if (error?.response?.status === 403 && esCanviCodi(error.response.data)
                && error?.config && esUrlApi(axios.getUri(error.config))) {
            gestionarCanviCodi();
        }
        return Promise.reject(error);
    });
    // En captura: compta també l'activitat dels components que aturen la propagació de l'esdeveniment
    ESDEVENIMENTS_ACTIVITAT.forEach((e) =>
        window.addEventListener(e, comprovarSessioSiCal, { capture: true, passive: true }));
    document.addEventListener('visibilitychange', onVisibilitat);
};

/** Indica si la sessió ha caducat i no s'ha pogut recuperar amb la recàrrega. */
export const useSessioCaducada = (): boolean =>
    React.useSyncExternalStore(
        (onChange) => {
            subscriptors.add(onChange);
            return () => {
                subscriptors.delete(onChange);
            };
        },
        () => caducada
    );

export const PantallaSessioCaducada: React.FC = () => {
    const { t } = useTranslation();
    return (
        <Box
            component="main"
            sx={{ display: 'flex', flexDirection: 'column', justifyContent: 'center', alignItems: 'center', height: '100vh', gap: 2 }}>
            <Typography component="h1" variant="h6">{t('common.sessio.caducada')}</Typography>
            <Button variant="contained" onClick={iniciarSessio}>
                {t('common.sessio.iniciar')}
            </Button>
        </Box>
    );
};
