import React from 'react';
import { Box, Icon } from '@mui/material';
import { useTranslation } from 'react-i18next';
import { icons } from '../util/icons.ts';
import {
    agruparInteressats,
    filaInteressat,
    InteressatDades,
    nomSenseCodi,
    parseCodiNom,
    textCodiNom,
    TipusPersona,
} from '../util/personaUtils.ts';

const ICONES: Record<TipusPersona, string> = {
    usuari: icons.usuariAplicacio,
    personaFisica: icons.personaFisica,
    personaJuridica: icons.personaJuridica,
    administracio: icons.administracio,
    representant: icons.representant,
    rol: icons.rol,
};

// Text només per a lectors de pantalla (mateix patró que el visuallyHidden de MUI).
const visuallyHiddenSx = {
    border: 0,
    clip: 'rect(0 0 0 0)',
    height: '1px',
    margin: '-1px',
    overflow: 'hidden',
    padding: 0,
    position: 'absolute',
    whiteSpace: 'nowrap',
    width: '1px',
} as const;

/**
 * Contenidor de les persones d'una cel·la. És una llista perquè, dins un <div>, el text de diverses persones
 * passa de 150 caràcters i l'OAW (verificació 1.5) el dona per paràgraf sense marcar.
 */
export const PersonaList: React.FC<{ children: React.ReactNode }> = ({ children }) => (
    <Box
        component="ul"
        sx={{
            listStyle: 'none',
            m: 0,
            p: 0,
            width: '100%',
            minWidth: 0,
            // El tema alinea a dalt les cel·les amb renderCell
            alignSelf: 'center',
            lineHeight: 1.5,
        }}
    >
        {children}
    </Box>
);

export interface PersonaLineProps {
    tipus: TipusPersona;
    nom?: string;
    /** NIF o codi d'administració que es mostra davant el nom. */
    document?: string;
    /** Codi que només es mostra en passar el ratolí (per defecte, el document). */
    codi?: string;
    sagnat?: boolean;
    /** Avisos que acompanyen la persona. */
    children?: React.ReactNode;
}

/** Una persona en una sola línia: icona del tipus, document i nom, tallats si no hi caben. */
export const PersonaLine: React.FC<PersonaLineProps> = ({ tipus, nom, document: numDocument, codi, sagnat, children }) => {
    const { t } = useTranslation();

    return (
        <Box
            component="li"
            title={textCodiNom(codi ?? numDocument, nom)}
            sx={{ display: 'flex', alignItems: 'center', minWidth: 0, pl: sagnat ? 2 : 0 }}
        >
            {/* "inherit" evita la mida i el marge que StyledMuiGrid posa a les icones de les cel·les */}
            <Icon fontSize="inherit" sx={{ fontSize: '1.15rem', flexShrink: 0, mr: 0.75, color: 'text.secondary' }}>
                {ICONES[tipus]}
            </Icon>
            <Box component="span" sx={visuallyHiddenSx}>{`${t(`common.persona.${tipus}`)}: `}</Box>
            <Box component="span" sx={{ minWidth: 0, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {numDocument && (
                    <Box component="strong" sx={{ mr: 0.5 }}>
                        {numDocument}{' '}
                    </Box>
                )}
                {nom}
            </Box>
            {children}
        </Box>
    );
};

interface UsuariReference {
    id: string;
    description?: string;
}

interface UsuariCellProps {
    /** Referència (o referències) a usuaris. */
    value?: UsuariReference | UsuariReference[] | null;
    /** Alternativa a `value` quan arriben el codi i el text "Nom (codi)" per separat. */
    codi?: string;
    text?: string;
}

/** Usuaris d'una cel·la, un per línia: només el nom, amb el codi en passar el ratolí. */
export const UsuariCell: React.FC<UsuariCellProps> = ({ value, codi, text }) => {
    const referencies = value ? [value].flat() : codi || text ? [{ id: codi ?? '', description: text }] : [];

    if (!referencies.length) {
        return null;
    }

    return (
        <PersonaList>
            {referencies.map(({ id, description }) => (
                <PersonaLine key={id} tipus="usuari" codi={id} nom={nomSenseCodi(description, id)} />
            ))}
        </PersonaList>
    );
};

/** Destinatari d'un permís: un usuari (amb "Nom (codi)" a `nomComplet`) o un rol. */
export const PermisSidCell: React.FC<{ principal?: string; sid?: string; nomComplet?: string }> = ({ principal, sid, nomComplet }) => {
    if (!sid) {
        return null;
    }

    const esRol = principal === 'ROL';
    // D'un usuari que ja no existeix es conserva el codi a la vista: el servidor envia "Usuari no trobat (codi)"
    const noTrobat = nomComplet?.startsWith('Usuari no trobat');

    return (
        <PersonaList>
            <PersonaLine
                tipus={esRol ? 'rol' : 'usuari'}
                codi={sid}
                nom={esRol || noTrobat ? (nomComplet ?? sid) : nomSenseCodi(nomComplet, sid)}
            />
        </PersonaList>
    );
};

interface InteressatCellProps {
    interessat?: InteressatDades | null;
    /** Per a les graelles que ja tenen el document en una altra columna: només es mostra en passar el ratolí. */
    senseDocument?: boolean;
    children?: React.ReactNode;
}

/** Un sol interessat. */
export const InteressatCell: React.FC<InteressatCellProps> = ({ interessat, senseDocument, children }) => {
    if (!interessat) {
        return null;
    }

    const { tipus, document: numDocument, nom } = filaInteressat(interessat);

    return (
        <PersonaList>
            <PersonaLine tipus={tipus} codi={numDocument} document={senseDocument ? undefined : numDocument} nom={nom}>
                {children}
            </PersonaLine>
        </PersonaList>
    );
};

interface RepresentantCellProps {
    /** Referència amb la descripció "NIF - Nom". */
    reference?: { description?: string } | null;
    /** Dades completes del representant, si la graella les té. Tenen preferència sobre la referència. */
    info?: InteressatDades | null;
    children?: React.ReactNode;
}

/** El representant en una columna pròpia: document i nom. */
export const RepresentantCell: React.FC<RepresentantCellProps> = ({ reference, info, children }) => {
    if (!reference && !info) {
        return null;
    }

    const { document: numDocument, nom } = info ? filaInteressat(info) : parseCodiNom(reference?.description);

    return (
        <PersonaList>
            <PersonaLine tipus="representant" document={numDocument} nom={nom}>
                {children}
            </PersonaLine>
        </PersonaList>
    );
};

/** Interessats d'una cel·la, un per línia, amb els representants a sota dels seus representats. */
export const InteressatsCell: React.FC<{ interessats?: InteressatDades[] | null }> = ({ interessats }) => {
    const files = agruparInteressats(interessats);

    if (!files.length) {
        return null;
    }

    return (
        <PersonaList>
            {files.map(({ key, ...fila }) => (
                <PersonaLine key={key} {...fila} />
            ))}
        </PersonaList>
    );
};
