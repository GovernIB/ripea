import { describe, it, expect } from 'vitest';
import {
    agruparInteressats,
    nomCompletInteressat,
    nomSenseCodi,
    parseCodiNom,
    textCodiNom,
    tipusInteressat,
} from '@src/util/personaUtils';

describe('nomSenseCodi', () => {
    it('treu el codi, amb espai o sense', () => {
        expect(nomSenseCodi('Ripea Usuari (u000)', 'u000')).toBe('Ripea Usuari');
        expect(nomSenseCodi('Ripea Usuari(u000)', 'u000')).toBe('Ripea Usuari');
    });

    it('conserva els parèntesis que formen part del nom', () => {
        expect(nomSenseCodi('Joan (Joanet) Serra (u001)', 'u001')).toBe('Joan (Joanet) Serra');
        expect(nomSenseCodi('Joan Serra (baixa)', 'u001')).toBe('Joan Serra (baixa)');
    });

    it('torna el codi si no hi ha nom', () => {
        expect(nomSenseCodi(undefined, 'u001')).toBe('u001');
        expect(nomSenseCodi('u001', 'u001')).toBe('u001');
    });
});

describe('textCodiNom', () => {
    it('uneix codi i nom sense repetir-los', () => {
        expect(textCodiNom('u000', 'Ripea Usuari')).toBe('u000 - Ripea Usuari');
        expect(textCodiNom('u000', 'u000')).toBe('u000');
        expect(textCodiNom(undefined, 'Ripea Usuari')).toBe('Ripea Usuari');
    });
});

describe('parseCodiNom', () => {
    it('separa pel primer guió', () => {
        expect(parseCodiNom('12312312N - Conselleria - Serveis')).toEqual({ document: '12312312N', nom: 'Conselleria - Serveis' });
    });

    it('descarta el document "null"', () => {
        expect(parseCodiNom('null - Nom')).toEqual({ document: undefined, nom: 'Nom' });
    });
});

describe('tipusInteressat', () => {
    it('reconeix els tres vocabularis de tipus', () => {
        expect(tipusInteressat('InteressatPersonaJuridicaEntity')).toBe('personaJuridica');
        expect(tipusInteressat('ADMINISTRACIO')).toBe('administracio');
        expect(tipusInteressat('2')).toBe('personaFisica');
    });
});

describe('nomCompletInteressat', () => {
    it('uneix nom i llinatges, o usa la raó social', () => {
        expect(nomCompletInteressat({ nom: 'Joan', llinatge1: 'Serra' })).toBe('Joan Serra');
        expect(nomCompletInteressat({ raoSocial: 'Societat' })).toBe('Societat');
        expect(nomCompletInteressat(undefined)).toBe('');
    });
});

describe('agruparInteressats', () => {
    const titular = {
        id: 1,
        tipus: 'InteressatPersonaFisicaEntity',
        documentNum: '12312312N',
        nomComplet: 'Titular',
        representant: { id: 3, description: '77788899N - Representant' },
    };
    const juridica = { id: 2, tipus: 'InteressatPersonaJuridicaEntity', documentNum: '11111111T', nomComplet: 'Societat' };
    const representant = {
        id: 3,
        tipus: 'InteressatPersonaFisicaEntity',
        documentNum: '77788899N',
        nomComplet: 'Representant',
        esRepresentant: true,
    };

    it('posa cada representant a sota del seu representat', () => {
        const files = agruparInteressats([representant, titular, juridica]);

        expect(files.map((f) => [f.nom, f.tipus, f.sagnat])).toEqual([
            ['Titular', 'personaFisica', false],
            ['Representant', 'representant', true],
            ['Societat', 'personaJuridica', false],
        ]);
    });

    it('repeteix el representant compartit', () => {
        const files = agruparInteressats([titular, { ...juridica, representant: { id: 3 } }, representant]);

        expect(files.filter((f) => f.tipus === 'representant')).toHaveLength(2);
        expect(new Set(files.map((f) => f.key)).size).toBe(files.length);
    });

    it('usa la descripció de la referència si el representant no és a la llista', () => {
        const files = agruparInteressats([titular]);

        expect(files[1]).toMatchObject({ document: '77788899N', nom: 'Representant', tipus: 'representant', sagnat: true });
    });

    it('pren el representant de representantInfo, com a les anotacions de registre', () => {
        const files = agruparInteressats([
            {
                id: 1,
                tipus: 'PERSONA_FISICA',
                documentNumero: '12312312N',
                nomComplet: 'Titular',
                representant: { id: 3, description: 'null - Representant' },
                representantInfo: { id: 3, tipus: 'PERSONA_FISICA', documentNumero: '77788899N', nomComplet: 'Representant' },
            },
        ]);

        expect(files[1]).toMatchObject({ document: '77788899N', nom: 'Representant', tipus: 'representant', sagnat: true });
    });

    it('mostra al final el representant sense representat', () => {
        const files = agruparInteressats([representant, juridica]);

        expect(files.map((f) => [f.nom, f.sagnat])).toEqual([
            ['Societat', false],
            ['Representant', false],
        ]);
    });

    it('admet una llista buida o inexistent', () => {
        expect(agruparInteressats(undefined)).toEqual([]);
    });
});
