import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import {
    InteressatCell,
    InteressatsCell,
    PermisSidCell,
    RepresentantCell,
    UsuariCell,
} from '@src/components/PersonaCell';

vi.mock('react-i18next', () => ({
    useTranslation: () => ({ t: (key: string) => key }),
}));

describe('UsuariCell', () => {
    it('mostra només el nom, amb la icona d\'usuari i "codi - nom" en passar el ratolí', () => {
        render(<UsuariCell value={{ id: 'u000', description: 'Ripea Usuari (u000)' }} />);

        const linia = screen.getByRole('listitem');
        expect(linia).toHaveAttribute('title', 'u000 - Ripea Usuari');
        expect(linia).toHaveTextContent('account_circle');
        expect(linia).toHaveTextContent('Ripea Usuari');
        expect(linia).not.toHaveTextContent('(u000)');
    });

    it('accepta el codi i el text per separat', () => {
        render(<UsuariCell codi="u000" text="Ripea Usuari (u000)" />);

        expect(screen.getByRole('listitem')).toHaveAttribute('title', 'u000 - Ripea Usuari');
    });

    it('pinta una línia per usuari', () => {
        render(
            <UsuariCell
                value={[
                    { id: 'u000', description: 'Primer (u000)' },
                    { id: 'u001', description: 'Segon (u001)' },
                ]}
            />
        );

        expect(screen.getAllByRole('listitem')).toHaveLength(2);
    });

    it('no pinta res sense usuari', () => {
        const { container } = render(<UsuariCell value={null} />);

        expect(container).toBeEmptyDOMElement();
    });
});

describe('PermisSidCell', () => {
    it("mostra l'usuari sense codi", () => {
        render(<PermisSidCell principal="USUARI" sid="u000" nomComplet="Ripea Usuari (u000)" />);

        const linia = screen.getByRole('listitem');
        expect(linia).toHaveAttribute('title', 'u000 - Ripea Usuari');
        expect(linia).toHaveTextContent('account_circle');
        expect(linia).not.toHaveTextContent('(u000)');
    });

    it('distingeix els rols', () => {
        render(<PermisSidCell principal="ROL" sid="IPA_ADMIN" nomComplet="IPA_ADMIN" />);

        expect(screen.getByRole('listitem')).toHaveTextContent('badge');
    });

    it("conserva el codi a la vista si l'usuari no existeix", () => {
        render(<PermisSidCell principal="USUARI" sid="u999" nomComplet="Usuari no trobat (u999)" />);

        expect(screen.getByRole('listitem')).toHaveTextContent('Usuari no trobat (u999)');
    });
});

describe('InteressatCell', () => {
    const interessat = { id: 1, tipus: 'PERSONA_JURIDICA', documentNumero: '11111111T', nomComplet: 'Societat' };

    it('deixa el document només al títol quan té columna pròpia', () => {
        render(<InteressatCell interessat={interessat} senseDocument />);

        const linia = screen.getByRole('listitem');
        expect(linia).toHaveAttribute('title', '11111111T - Societat');
        expect(linia).toHaveTextContent('business');
        expect(linia).not.toHaveTextContent('11111111T');
    });

    it("manté els avisos que acompanyen l'interessat", () => {
        render(
            <InteressatCell interessat={interessat}>
                <span>avís</span>
            </InteressatCell>
        );

        expect(screen.getByRole('listitem')).toHaveTextContent('11111111T Societatavís');
    });
});

describe('RepresentantCell', () => {
    it('separa el NIF i el nom de la referència', () => {
        render(<RepresentantCell reference={{ description: '77788899N - NomRep' }} />);

        const linia = screen.getByRole('listitem');
        expect(linia).toHaveAttribute('title', '77788899N - NomRep');
        expect(linia).toHaveTextContent('supervisor_account');
        expect(linia).toHaveTextContent('77788899N NomRep');
    });

    it('no pinta res sense representant', () => {
        const { container } = render(<RepresentantCell reference={null} />);

        expect(container).toBeEmptyDOMElement();
    });
});

describe('InteressatsCell', () => {
    it('mostra primer el NIF i després el nom, amb la icona de cada tipus', () => {
        render(
            <InteressatsCell
                interessats={[
                    { id: 1, tipus: 'InteressatPersonaJuridicaEntity', documentNum: '11111111T', nomComplet: 'Societat' },
                    { id: 2, tipus: 'InteressatAdministracioEntity', documentNum: 'A04003003', nomComplet: 'Administració' },
                ]}
            />
        );

        const [juridica, administracio] = screen.getAllByRole('listitem');
        expect(juridica).toHaveAttribute('title', '11111111T - Societat');
        expect(juridica.textContent).toMatch(/^business.*11111111T Societat$/);
        expect(administracio.textContent).toMatch(/^account_balance.*A04003003 Administració$/);
    });

    it('no pinta res sense interessats', () => {
        const { container } = render(<InteressatsCell interessats={[]} />);

        expect(container).toBeEmptyDOMElement();
    });
});
