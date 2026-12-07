/**
 * Transformacions de les dades d'usuaris i interessats que arriben de l'API per mostrar-les a les graelles
 * (veure components/PersonaCell).
 */

export type TipusInteressat = 'personaFisica' | 'personaJuridica' | 'administracio';

export type TipusPersona = TipusInteressat | 'usuari' | 'representant' | 'rol';

/** Camps d'un interessat (d'expedient o d'anotació de registre) necessaris per mostrar-lo. */
export interface InteressatDades {
    id: number | string;
    tipus?: string;
    documentNum?: string;
    documentNumero?: string;
    nomComplet?: string;
    esRepresentant?: boolean;
    representant?: { id: number | string; description?: string } | null;
    /** Dades del representant quan no forma part de la llista (anotacions de registre). */
    representantInfo?: InteressatDades | null;
}

export interface FilaInteressat {
    key: string;
    tipus: TipusPersona;
    document?: string;
    nom: string;
    /** Representant pintat a sota del seu representat. */
    sagnat: boolean;
}

/**
 * Nom sense el codi, per a textos "Nom (codi)" o "Nom(codi)". Només es treu el sufix exacte del codi, perquè
 * els parèntesis que formin part del nom es conservin. Sense nom es torna el codi.
 */
export const nomSenseCodi = (text?: string | null, codi?: string | null): string => {
    if (!text) {
        return codi ?? '';
    }
    if (!codi) {
        return text;
    }
    const sufix = [` (${codi})`, `(${codi})`].find((s) => text.endsWith(s));
    return (sufix ? text.slice(0, -sufix.length).trim() : text) || codi;
};

/** Text "codi - nom" que es mostra en passar el ratolí. */
export const textCodiNom = (codi?: string | null, nom?: string | null): string =>
    codi && nom && codi !== nom ? `${codi} - ${nom}` : nom || codi || '';

/** Separa la descripció "NIF - Nom" d'una referència a un interessat. */
export const parseCodiNom = (text?: string | null): { document?: string; nom: string } => {
    if (!text) {
        return { nom: '' };
    }
    const separador = text.indexOf(' - ');
    if (separador < 0) {
        return { nom: text };
    }
    const document = text.slice(0, separador);
    // El servidor concatena "null" quan l'interessat no té document
    return { document: document === 'null' ? undefined : document, nom: text.slice(separador + 3) };
};

// Tipus d'interessat dels recursos d'interessat, de les anotacions de registre i de la importació des del SGD
const TIPUS_INTERESSAT: Record<string, TipusInteressat> = {
    InteressatPersonaFisicaEntity: 'personaFisica',
    InteressatPersonaJuridicaEntity: 'personaJuridica',
    InteressatAdministracioEntity: 'administracio',
    PERSONA_FISICA: 'personaFisica',
    PERSONA_JURIDICA: 'personaJuridica',
    ADMINISTRACIO: 'administracio',
    '1': 'administracio',
    '2': 'personaFisica',
    '3': 'personaJuridica',
};

export const tipusInteressat = (tipus?: string | null): TipusInteressat => TIPUS_INTERESSAT[tipus ?? ''] ?? 'personaFisica';

export const filaInteressat = (interessat: InteressatDades): FilaInteressat => ({
    key: `${interessat.id}`,
    tipus: interessat.esRepresentant ? 'representant' : tipusInteressat(interessat.tipus),
    document: interessat.documentNum ?? interessat.documentNumero,
    nom: interessat.nomComplet ?? '',
    sagnat: false,
});

/** Nom complet a partir dels camps solts, per a les dades que no el porten calculat (importació des del SGD). */
export const nomCompletInteressat = (interessat?: {
    raoSocial?: string;
    nom?: string;
    llinatge1?: string;
    llinatge2?: string;
} | null): string =>
    interessat?.raoSocial || [interessat?.nom, interessat?.llinatge1, interessat?.llinatge2].filter(Boolean).join(' ');

/**
 * Ordena els interessats de manera que cada representant surti a sota del seu representat. Als expedients els
 * representants venen dins la llista i a les anotacions dins "representantInfo" de cada representat.
 * Un representant compartit es repeteix; un sense representat surt al final.
 */
export const agruparInteressats = (interessats?: InteressatDades[] | null): FilaInteressat[] => {
    const llista = interessats ?? [];
    const perId = new Map(llista.map((interessat) => [interessat.id, interessat]));
    const representantsPintats = new Set<unknown>();
    const files: FilaInteressat[] = [];

    llista
        .filter((interessat) => !interessat.esRepresentant)
        .forEach((interessat) => {
            files.push(filaInteressat(interessat));
            const referencia = interessat.representant;
            if (!referencia) {
                return;
            }
            representantsPintats.add(referencia.id);
            const representant = perId.get(referencia.id) ?? interessat.representantInfo;
            files.push({
                ...(representant ? filaInteressat(representant) : parseCodiNom(referencia.description)),
                key: `${interessat.id}-${referencia.id}`,
                tipus: 'representant',
                sagnat: true,
            });
        });

    llista
        .filter((interessat) => interessat.esRepresentant && !representantsPintats.has(interessat.id))
        .forEach((interessat) => files.push(filaInteressat(interessat)));

    return files;
};
