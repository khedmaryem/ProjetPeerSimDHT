import peersim.config.Configuration;
import peersim.core.Control;
import peersim.core.Network;
import peersim.core.Node;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;
public class Initializer implements Control {
    private final int protocolID;
    private final Random random;
    public Initializer(String prefix) {
        // Récupère l'ID du protocole "dht" depuis la config
        this.protocolID = Configuration.getPid(prefix + ".protocol");
        this.random = new Random();
    }
    @Override
    public boolean execute() {
        System.out.println("\n=== DEMARRAGE DE LA DHT ===");

        // Etape 1 : premier noeud seul dans l'anneau
        Node premier = Network.get(0);
        MonProtocoleDHT premierP = (MonProtocoleDHT) premier.getProtocol(protocolID);
        premierP.monID       = random.nextInt(10000);
        premierP.voisinGauche = premier;  // pointe vers lui-même
        premierP.voisinDroit  = premier;  // pointe vers lui-même
        System.out.println("Premier noeud: ID=" + premierP.monID + " (voisins = lui-meme)");

        // Etape 2 : les autres noeuds rejoignent un par un
        System.out.println("\n--- Arrivees ---");
        for (int i = 1; i < Network.size(); i++) {
            Node nouveau = Network.get(i);
            MonProtocoleDHT nouveauP = (MonProtocoleDHT) nouveau.getProtocol(protocolID);
            nouveauP.monID = random.nextInt(10000);
            // Contact = le premier noeud (on peut contacter n'importe lequel)
            nouveauP.join(nouveau, premier, protocolID);
        }

        // Etape 3 : afficher l'anneau final
        System.out.println("\n--- Anneau apres tous les joins ---");
        afficherAnneau(premier, protocolID);

        // Etape 4 : simuler un départ
        System.out.println("\n--- Depart d'un noeud ---");
        Node partant = Network.get(2);
        MonProtocoleDHT partantP = (MonProtocoleDHT) partant.getProtocol(protocolID);
        partantP.leave(protocolID);

        // Etape 5 : afficher l'anneau après le départ
        System.out.println("\n--- Anneau apres le leave ---");
        // Trouver un noeud encore actif pour parcourir l'anneau
        Node actif = Network.get(0);
        MonProtocoleDHT actifP = (MonProtocoleDHT) actif.getProtocol(protocolID);
        if (actifP.voisinDroit != null) {
            afficherAnneau(actif, protocolID);
        }

        return false;
    }

    // Parcourt et affiche tous les noeuds de l'anneau
    private void afficherAnneau(Node depart, int protocolID) {
        Node curseur = depart;
        int count = 0;
        do {
            MonProtocoleDHT p = (MonProtocoleDHT) curseur.getProtocol(protocolID);
            System.out.println("  [" + p.monID + "]");
            curseur = p.voisinDroit;
            count++;
            if (count > Network.size()) break; // sécurité boucle infinie
        } while (curseur != depart);
        System.out.println("  Total: " + count + " noeuds");
    }
}