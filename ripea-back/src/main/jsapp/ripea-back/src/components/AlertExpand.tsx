import { useState } from 'react';
import { Alert, Collapse, Icon, IconButton } from '@mui/material';
import Box from '@mui/material/Box';
import AlertTitle from '@mui/material/AlertTitle';
import { useTranslation } from 'react-i18next';
import ContingutLink from './ContingutLink';
import { icons } from '../util/icons';
import { esNomesText } from './AccessibilitatTema';

type LinkAlertExpandProps = {
    id: string;
    texte: string;
    codi: string;
};

/** Enllaç a l'expedient dins d'un avis: navega a la pestanya actual, no n'obre una de nova. */
export const LinkAlertExpand = (props: LinkAlertExpandProps) => {
    const { id, texte, codi, ...other } = props;

    return (
        <>
            {texte}
            <ContingutLink id={id} novaPestanya={false} {...other}>
                {codi}
            </ContingutLink>
        </>
    );
};

const AlertExpand = (props: any) => {
    // linkChildrenRestants: elements que no s'enllacen (el backend només n'envia els primers)
    const { title, label, sx, children, onClose, action, linkChildren, linkChildrenRestants, closeLabel, showDetailLabel, hideDetailLabel, ...other } = props;
    const { t, i18n } = useTranslation();
    const [verDetalles, setVerDetalles] = useState(false);
    const restants = Number(linkChildrenRestants ?? 0);

    const toggleDetalles = () => setVerDetalles((prev) => !prev);

    return (
        <>
            <Alert
                {...other}
                sx={{
                    py: 0,
                    px: 1.5,
                    alignItems: 'center',
                    fontSize: '0.85rem',
                    minHeight: 'unset',
                    lineHeight: 1.3,
                    ...sx, // permite sobrescribir desde fuera
                }}
                action={
                    <>
                        {action}
                        <IconButton
                            aria-label={(verDetalles ? hideDetailLabel : showDetailLabel) ?? 'ver detalles'}
                            color="inherit"
                            size="small"
                            onClick={toggleDetalles}
                        >
                            <Icon sx={{ m: 0 }}>{verDetalles ? icons.plega : icons.desplega}</Icon>
                        </IconButton>
                        {onClose && (
                            <IconButton aria-label={closeLabel} color="inherit" size="small" onClick={() => onClose?.()}>
                                <Icon sx={{ m: 0 }}>{icons.cancela}</Icon>
                            </IconButton>
                        )}
                    </>
                }
            >
                {title && <AlertTitle sx={{ m: 0, lineHeight: 1.4 }}>{title}</AlertTitle>}
                {label}
                <Collapse in={verDetalles}>
                    {/* Els enllaços als expedients o un text pla formen un paràgraf: dins un <div>, l'OAW
                        (verificació 1.5) els dona per paràgraf sense marcar quan passen de 150 caràcters.
                        Amb un altre contingut es manté el <div>: dins un <p> no hi pot haver blocs. */}
                    <Box
                        component={linkChildren || esNomesText(children) ? 'p' : 'div'}
                        sx={{ mt: 1, mb: 0 }}>
                        {linkChildren
                            ? <>
                                  {linkChildren.map((link: any, index: number) => (
                                      <span key={link.id}>
                                          <LinkAlertExpand {...link} />
                                          {index < linkChildren.length - 1 && ', '}
                                      </span>
                                  ))}
                                  {restants > 0 && ' ' + t(
                                      restants === 1 ? 'common.avisExpedientsRestants_1' : 'common.avisExpedientsRestants_n',
                                      { num: restants.toLocaleString(i18n.language) })}
                              </>
                            : children}{' '}
                    </Box>
                </Collapse>
            </Alert>
        </>
    );
};
export default AlertExpand;
