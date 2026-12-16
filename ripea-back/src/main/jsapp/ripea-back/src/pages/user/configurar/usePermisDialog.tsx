import {ReactNode, useCallback, useState} from "react";
import {MuiDialog} from "reactlib";

type UsePermisDialogProps = {
    /** Títol de la modal per a la fila seleccionada. */
    title: (row: any) => string;
    /** Contingut de la modal (la graella de permisos) per a la fila seleccionada. */
    content: (row: any) => ReactNode;
    /** Es crida en tancar la modal, per refrescar el nombre de permisos de la graella de fons. */
    refresh?: () => void;
};

/**
 * Finestra modal amb els permisos d'una fila d'un llistat (entitat, grup, procediment, òrgan gestor),
 * per obrir-la sense sortir de la pantalla de llistat (no es perd la pàgina, la vista ni l'scroll).
 */
const usePermisDialog = ({title, content, refresh}: UsePermisDialogProps) => {
    const [row, setRow] = useState<any>();
    const [open, setOpen] = useState<boolean>(false);

    // Estable entre renders: les columnes que l'usen es poden memoritzar
    const handleShow = useCallback((row: any) => {
        setRow(row);
        setOpen(true);
    }, []);

    // La fila no es buida en tancar: la modal encara es veu durant l'animació de sortida i el títol
    // quedaria sense nom. MUI desmunta el contingut quan la modal acaba de tancar-se.
    const handleClose = () => {
        setOpen(false);
        refresh?.();
    };

    const dialog =
        <MuiDialog
            open={open}
            closeCallback={handleClose}
            title={row ? title(row) : undefined}
            componentProps={{fullWidth: true, maxWidth: 'xl'}}
        >
            {row && content(row)}
        </MuiDialog>;

    return {
        handleShow,
        handleClose,
        dialog,
    };
};
export default usePermisDialog;
