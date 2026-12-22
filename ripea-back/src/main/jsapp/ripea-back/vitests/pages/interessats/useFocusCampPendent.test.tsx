import {render, screen} from '@testing-library/react';
import {Autocomplete, MenuItem, TextField} from '@mui/material';
import {useRef} from 'react';
import {afterEach, beforeEach, describe, expect, it, vi} from 'vitest';
import useFocusCampPendent from '../../../src/pages/interessats/useFocusCampPendent';

// Els mateixos components MUI que fan servir els camps del formulari
const Formulari = ({camps, paisDesactivat}: {camps?: string[], paisDesactivat?: boolean}) => {
    const campsRef = useRef(camps);
    const ref = useFocusCampPendent(campsRef, true);
    return <div ref={ref}>
        <Autocomplete {...{name: 'pais'}} options={[]} disabled={paisDesactivat}
                      renderInput={(params) => <TextField {...params} label="País"/>}/>
        <TextField name="codiPostal" label="Codi postal"/>
        <TextField select name="adressaTipusVia" label="Tipus de via" value=""><MenuItem value="">-</MenuItem></TextField>
        <TextField name="adresa" label="Adreça" multiline/>
    </div>
}

describe('useFocusCampPendent', () => {
    beforeEach(() => { vi.useFakeTimers(); });
    afterEach(() => { vi.useRealTimers(); });

    const mostra = (camps?: string[], paisDesactivat?: boolean) => {
        render(<Formulari camps={camps} paisDesactivat={paisDesactivat}/>);
        vi.advanceTimersByTime(100);
    };

    it('enfoca el primer camp pendent segons l\'ordre del formulari', () => {
        mostra(['adresa', 'codiPostal']);
        expect(document.activeElement).toBe(screen.getByRole('textbox', {name: 'Codi postal'}));
    });
    it('enfoca un autocomplet', () => {
        mostra(['pais']);
        expect(document.activeElement).toBe(screen.getByRole('combobox', {name: 'País'}));
    });
    it('enfoca un desplegable', () => {
        mostra(['adressaTipusVia']);
        expect(document.activeElement?.getAttribute('role')).toBe('combobox');
        expect(document.activeElement?.closest('.MuiFormControl-root')?.textContent).toContain('Tipus de via');
    });
    it('enfoca una àrea de text', () => {
        mostra(['adresa']);
        expect(document.activeElement).toBe(screen.getByRole('textbox', {name: 'Adreça'}));
    });
    it('se salta els camps desactivats', () => {
        mostra(['pais', 'codiPostal'], true);
        expect(document.activeElement).toBe(screen.getByRole('textbox', {name: 'Codi postal'}));
    });
    it('no toca el focus si no hi ha camps pendents', () => {
        mostra(undefined);
        expect(document.activeElement).toBe(document.body);
    });
});
