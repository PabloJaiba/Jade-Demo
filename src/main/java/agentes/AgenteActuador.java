package agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Agente Actuador: recibe órdenes del coordinador y simula el encendido
 * y apagado de la ventilación, mostrando en consola solo los cambios de estado.
 */
public class AgenteActuador extends Agent {

    // Null indica que aún no se ha recibido ninguna orden inicial
    private Boolean ventilacionEncendida = null;

    @Override
    protected void setup() {
        System.out.println("[Actuador] Agente '" + getLocalName() + "' iniciado.");

        // Escucha continuamente mensajes REQUEST provenientes del coordinador
        final MessageTemplate plantillaRequest = MessageTemplate.MatchPerformative(ACLMessage.REQUEST);

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage mensaje = receive(plantillaRequest);
                if (mensaje == null) {
                    block();
                    return;
                }

                procesarOrden(mensaje);
            }
        });
    }

    private void procesarOrden(ACLMessage mensaje) {
        String orden = mensaje.getContent();
        if (orden == null) {
            System.err.println("[Actuador] Orden recibida sin contenido.");
            return;
        }

        String ordenNormalizada = orden.trim().toUpperCase();
        boolean encender;

        if ("ENCENDER".equals(ordenNormalizada)) {
            encender = true;
        } else if ("APAGAR".equals(ordenNormalizada)) {
            encender = false;
        } else {
            System.err.println("[Actuador] Orden desconocida: '" + orden + "'");
            return;
        }

        // Solo muestra el cambio en consola cuando el estado realmente cambia
        if (ventilacionEncendida == null || ventilacionEncendida.booleanValue() != encender) {
            ventilacionEncendida = Boolean.valueOf(encender);
            String estadoTexto = encender ? "ENCENDIDA" : "APAGADA";
            System.out.println("[Actuador] Cambio de estado -> Ventilación " + estadoTexto + ".");
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[Actuador] Agente '" + getLocalName() + "' detenido.");
    }
}
