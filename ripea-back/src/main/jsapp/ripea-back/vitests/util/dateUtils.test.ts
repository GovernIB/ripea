import { describe, it, expect } from 'vitest';
import dayjs from 'dayjs';
import 'dayjs/locale/ca';
import 'dayjs/locale/es';
import { formatDayOfWeek, formatDia, formatDiaHora, getPickersLocaleText } from '@src/util/dateUtils';

// La pantalla d'inici rep les dates en tres formats segons el tipus del camp al backend (veure FilesLlistesInici).
describe('formatDia i formatDiaHora', () => {

    it('data sense hora (@Temporal DATE): el dia, sense desplaçar-lo per la zona horària', () => {
        expect(formatDia('2025-08-05')).toBe('05/08/2025');
    });

    it('data i hora sense zona (LocalDateTime, amb microsegons): hora local', () => {
        expect(formatDiaHora('2025-06-23T17:21:58.013123')).toBe('23/06/2025 17:21');
        expect(formatDia('2025-06-23T17:21:58.013123')).toBe('23/06/2025');
    });

    it('data i hora amb desplaçament (java.util.Date): convertida a l\'hora local', () => {
        const valor = '2026-11-19T13:38:34.410+00:00';
        const local = new Date(valor);
        const dosDigits = (n: number) => String(n).padStart(2, '0');
        const esperat = `${dosDigits(local.getDate())}/${dosDigits(local.getMonth() + 1)}/${local.getFullYear()} `
            + `${dosDigits(local.getHours())}:${dosDigits(local.getMinutes())}`;
        expect(formatDiaHora(valor)).toBe(esperat);
    });

    it('sense valor: text buit', () => {
        expect(formatDia(undefined)).toBe('');
        expect(formatDiaHora(null)).toBe('');
    });
});

// Set dies seguits a partir del primer de la setmana del locale, com fa el calendari de MUI
const capceleres = (locale: string) => {
    const inici = dayjs('2026-12-09').locale(locale).startOf('week');
    return [0, 1, 2, 3, 4, 5, 6].map((i) => formatDayOfWeek(inici.add(i, 'day')));
};

describe('formatDayOfWeek', () => {
    it('català: la setmana comença en dilluns i cada dia es distingeix', () => {
        expect(capceleres('ca')).toEqual(['Dl', 'Dt', 'Dc', 'Dj', 'Dv', 'Ds', 'Dg']);
    });

    it('castellà: la setmana comença en dilluns', () => {
        expect(capceleres('es')).toEqual(['Lu', 'Ma', 'Mi', 'Ju', 'Vi', 'Sá', 'Do']);
    });
});

describe('getPickersLocaleText', () => {
    it('català, amb les correccions sobre el paquet de MUI', () => {
        const textos = getPickersLocaleText('ca');
        expect(textos?.previousMonth).toBe('Mes anterior');
        expect(textos?.todayButtonLabel).toBe('Avui');
        expect(textos?.fieldClearLabel).toBe('Neteja el valor');
        expect(textos?.fieldYearPlaceholder?.({ digitAmount: 4, format: 'YYYY' })).toBe('AAAA');
    });

    it('castellà, amb «Día» accentuat', () => {
        const textos = getPickersLocaleText('es');
        expect(textos?.previousMonth).toBe('Mes anterior');
        expect(textos?.day).toBe('Día');
        expect(textos?.fieldYearPlaceholder?.({ digitAmount: 4, format: 'YYYY' })).toBe('AAAA');
    });

    it("altres idiomes: sense textos propis, MUI fa servir l'anglès", () => {
        expect(getPickersLocaleText('en')).toBeUndefined();
    });
});
