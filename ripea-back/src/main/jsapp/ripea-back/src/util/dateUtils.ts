import Moment from "moment/moment";
import { caES, esES } from '@mui/x-date-pickers/locales';
import type { Dayjs } from 'dayjs';

export const formatDate = (date: string, format: string = 'DD/MM/Y HH:mm:ss'): string | null => {
    return date ? Moment(date).format(format) : null;
}

/**
 * Dates de les llistes de la pantalla d'inici, que arriben en tres formats: data sense hora («2025-08-05»), data i
 * hora sense zona («2025-06-23T17:21:58.013123») i data i hora amb desplaçament («2026-11-19T13:38:34.410+00:00»).
 * Moment interpreta els dos primers com a hora local i converteix el tercer a l'hora local. Sense valor, text buit.
 */
export const formatDia = (date?: string | null): string => (date ? formatDate(date, 'DD/MM/Y') ?? '' : '');
export const formatDiaHora = (date?: string | null): string => (date ? formatDate(date, 'DD/MM/Y HH:mm') ?? '' : '');

export const formatIso = (date: string) =>{
    return formatDate(date, "Y-MM-DDTHH:mm:ss")
}

export const formatStartOfDay = (date: string) =>{
    return formatDate(date, "Y-MM-DDT00:00:00")
}

export const formatEndOfDay = (date: string) =>{
    return formatDate(date, "Y-MM-DDT23:59:59")
}

const formatDuracioEnDies = (dies: number | null | undefined, t: any): string | null => {
    if (dies == null) return null;
    if (dies <= 0) return t('page.tasca.detall.duracioFormat.mateixDia');
    const weeks = Math.floor(dies / 7);
    const remainingDays = dies % 7;
    let retorn = '';
    if (weeks > 0) {
        retorn += weeks === 1
            ? t('page.tasca.detall.duracioFormat.setmana_1')
            : t('page.tasca.detall.duracioFormat.setmana_n', { count: weeks });
    }
    if (remainingDays > 0) {
        const diaStr = remainingDays === 1
            ? t('page.tasca.detall.duracioFormat.dia_1')
            : t('page.tasca.detall.duracioFormat.dia_n', { count: remainingDays });
        retorn += retorn.length > 0 ? t('page.tasca.detall.duracioFormat.i') + diaStr : diaStr;
    }
    return retorn + '.';
}

const formatDiesRestants = (dataLimit: string | null | undefined, t: any): string | null => {
    if (!dataLimit) return null;
    const dFin = new Date(dataLimit);
    dFin.setHours(0, 0, 0, 0);
    const dAvui = new Date();
    dAvui.setHours(0, 0, 0, 0);
    if (dFin < dAvui) return t('page.tasca.detall.duracioFormat.expirada');
    if (dFin.getTime() === dAvui.getTime()) return t('page.tasca.detall.duracioFormat.avui');
    const diffMs = dFin.getTime() - dAvui.getTime();
    const days = Math.floor(diffMs / (1000 * 60 * 60 * 24)) + 1;
    return t('page.tasca.detall.duracioFormat.falten', { count: days });
}

export const formatDuracio = (
    duracio: number | null | undefined,
    dataLimit: string | null | undefined,
    t: any
): string | null => {
    const duracioStr = formatDuracioEnDies(duracio, t);
    const restantsStr = formatDiesRestants(dataLimit, t);
    if (duracioStr !== null) {
        if (!dataLimit) return duracioStr;
        return `${duracioStr} (${restantsStr})`;
    }
    return restantsStr;
}

/**
 * Capçalera d'un dia de la setmana als calendaris dels selectors de data. MUI X només en mostra la
 * inicial, que en català és una «D» per a tots set dies; aquí se'n mostren les dues lletres del
 * locale de la data (Dl, Dt... en català; Lu, Ma... en castellà).
 */
export const formatDayOfWeek = (date: Dayjs): string => {
    const dia = date.format('dd');
    return dia.charAt(0).toUpperCase() + dia.slice(1);
};

// Les traduccions oficials de MUI X porten alguns errors, que es corregeixen per damunt.
const PICKERS_LOCALE_TEXTS = {
    ca: {
        ...caES.components.MuiLocalizationProvider.defaultProps.localeText,
        todayButtonLabel: 'Avui',
        fieldClearLabel: 'Neteja el valor',
        fieldYearPlaceholder: (params: { digitAmount: number }) => 'A'.repeat(params.digitAmount),
        // El paquet les porta intercanviades
        timeTableLabel: "tria l'hora",
        dateTableLabel: 'tria la data',
    },
    es: {
        ...esES.components.MuiLocalizationProvider.defaultProps.localeText,
        day: 'Día',
        weekDay: 'Día de la semana',
    },
};

/** Textos dels selectors de data de MUI. Sense paquet per a l'idioma, MUI fa servir l'anglès. */
export const getPickersLocaleText = (language: string) =>
    PICKERS_LOCALE_TEXTS[language as keyof typeof PICKERS_LOCALE_TEXTS];
