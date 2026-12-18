import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';

/*
 * Comprovació de la sessió amb l'activitat de l'usuari i en tornar a la pestanya (sessioCaducada.tsx).
 * El mòdul guarda l'estat en variables de mòdul i s'instal·la una sola vegada: cada test el torna a
 * importar (vi.resetModules) i en treu els escoltadors en acabar.
 */

vi.mock('@src/i18n/i18n', () => ({ default: {} }));

const API = 'http://localhost:8080/ripeaback/api';
const URL_SESSIO = API + '/usuari/actual/sessio';
const INICI = new Date('2026-12-18T10:00:00Z').getTime();
const MARCA_INICI_SESSIO = 'ripea.sessioCaducada.intent';

const resposta = (status: number) => ({
    ok: status >= 200 && status < 300,
    status,
    type: 'basic',
    clone() {
        return this;
    },
    json: () => Promise.resolve({}),
}) as unknown as Response;

const fetchMock = vi.fn();
const treureEscoltadors: Array<() => void> = [];

/** Registra els escoltadors que afegeix el mòdul per poder-los treure en acabar el test. */
const espiarEscoltadors = (target: EventTarget) => {
    const original = target.addEventListener.bind(target);
    vi.spyOn(target, 'addEventListener').mockImplementation((tipus, escoltador, opcions) => {
        original(tipus, escoltador, opcions);
        treureEscoltadors.push(() => target.removeEventListener(tipus, escoltador, opcions));
    });
};

const instalar = async () => {
    const modul = await import('@src/components/sessioCaducada');
    modul.instalarDeteccioSenseSessio(API);
    return modul;
};

const avancar = (ms: number) => vi.setSystemTime(Date.now() + ms);

/** Deixa acabar les promeses pendents (la comprovació és asíncrona). */
const esperar = () => new Promise((resolve) => setTimeout(resolve, 0));

const crides = (url: string) => fetchMock.mock.calls.filter(([input]) => String(input) === url).length;

const teclejar = () => window.dispatchEvent(new KeyboardEvent('keydown', { key: 'a' }));

const tornarALaPestanya = () => {
    Object.defineProperty(document, 'visibilityState', { configurable: true, value: 'visible' });
    document.dispatchEvent(new Event('visibilitychange'));
};

describe('sessioCaducada: comprovació de la sessió', () => {
    beforeEach(() => {
        vi.resetModules();
        vi.useFakeTimers({ toFake: ['Date'] });
        vi.setSystemTime(INICI);
        sessionStorage.clear();
        fetchMock.mockReset();
        fetchMock.mockResolvedValue(resposta(204));
        window.fetch = fetchMock as unknown as typeof window.fetch;
        espiarEscoltadors(window);
        espiarEscoltadors(document);
    });

    afterEach(() => {
        treureEscoltadors.splice(0).forEach((treure) => treure());
        // Torna a la propietat de jsdom (Document.prototype)
        delete (document as unknown as { visibilityState?: string }).visibilityState;
        vi.restoreAllMocks();
        vi.useRealTimers();
    });

    it('no comprova la sessió durant el primer minut després de carregar la pàgina', async () => {
        await instalar();

        avancar(30_000);
        teclejar();
        await esperar();

        expect(crides(URL_SESSIO)).toBe(0);
    });

    it('amb l\'activitat, comprova la sessió si fa més d\'un minut i només una vegada per minut', async () => {
        await instalar();

        avancar(61_000);
        teclejar();
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);

        avancar(30_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);

        avancar(31_000);
        window.dispatchEvent(new MouseEvent('pointerdown'));
        await esperar();
        expect(crides(URL_SESSIO)).toBe(2);
    });

    it('una resposta correcta de qualsevol crida a l\'API compta com a comprovació', async () => {
        await instalar();

        avancar(50_000);
        fetchMock.mockResolvedValueOnce(resposta(200));
        await window.fetch(API + '/expedients');

        avancar(50_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(0);

        avancar(11_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);
    });

    it('una resposta d\'error de l\'API no compta com a comprovació', async () => {
        await instalar();

        avancar(50_000);
        fetchMock.mockResolvedValueOnce(resposta(500));
        await window.fetch(API + '/expedients');

        avancar(11_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);
    });

    it('les crides fora de l\'API no compten com a comprovació', async () => {
        await instalar();

        avancar(50_000);
        fetchMock.mockResolvedValueOnce(resposta(200));
        await window.fetch('http://localhost:8080/ripeaback/manifest');

        avancar(11_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);
    });

    it('en tornar a la pestanya, comprova la sessió i, si ha caducat, recarrega la pàgina', async () => {
        await instalar();
        fetchMock.mockResolvedValue(resposta(401));

        avancar(10 * 60_000);
        tornarALaPestanya();
        await esperar();

        expect(crides(URL_SESSIO)).toBe(1);
        // iniciarSessio() deixa la marca de l'intent just abans de recarregar
        expect(sessionStorage.getItem(MARCA_INICI_SESSIO)).toBe(String(Date.now()));
    });

    it('en tornar a la pestanya poc després d\'una crida, no comprova res', async () => {
        await instalar();

        avancar(40_000);
        tornarALaPestanya();
        await esperar();

        expect(crides(URL_SESSIO)).toBe(0);
    });

    it('amb la sessió caducada i sense recuperar, deixa de comprovar-la', async () => {
        // Hi ha hagut un intent de recuperar la sessió fa menys d'INICI_SESSIO_MARGE_MS (60 s) quan arriba el
        // 401: no es torna a recarregar, es mostra la pantalla de sessió caducada
        sessionStorage.setItem(MARCA_INICI_SESSIO, String(INICI + 30_000));
        await instalar();
        fetchMock.mockResolvedValue(resposta(401));

        avancar(61_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);
        expect(sessionStorage.getItem(MARCA_INICI_SESSIO)).toBe(String(INICI + 30_000));

        avancar(61_000);
        teclejar();
        await esperar();
        expect(crides(URL_SESSIO)).toBe(1);
    });
});
