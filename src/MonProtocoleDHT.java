import peersim.core.Node;
import peersim.cdsim.CDProtocol;
public class MonProtocoleDHT implements CDProtocol {

    // Variables (ID, voisinGauche, voisinDroit...)
    public long monID;
    public Node voisinGauche;
    public Node voisinDroit;

    // Constructeur obligatoire pour PeerSim
    public MonProtocoleDHT(String prefix) {
        this.monID = -1;
        this.voisinGauche = null;
        this.voisinDroit = null;
    }

    // Un noeud rejoint l'anneau en contactant "contact"
    public void join(Node moi, Node contact, int protocolID) {
        MonProtocoleDHT contactP = (MonProtocoleDHT) contact.getProtocol(protocolID);

        // Cas spécial : je suis le premier noeud, je suis mon propre voisin
        if (contactP.voisinDroit == null) {
            this.voisinGauche = moi;
            this.voisinDroit  = moi;
            System.out.println("JOIN: noeud " + monID + " est le premier noeud");
            return;
        }

        // Trouver ma place : chercher le bon endroit dans l'anneau
        Node curseur = contact;
        while (true) {
            MonProtocoleDHT curseurP = (MonProtocoleDHT) curseur.getProtocol(protocolID);
            MonProtocoleDHT droitP   = (MonProtocoleDHT) curseurP.voisinDroit.getProtocol(protocolID);

            // Je me place entre curseur et son voisin droit si mon ID est entre les deux
            if (estEntre(curseurP.monID, droitP.monID, this.monID)) {
                // Insertion : curseur <-> moi <-> droitP
                this.voisinGauche        = curseur;
                this.voisinDroit         = curseurP.voisinDroit;
                curseurP.voisinDroit     = moi;
                droitP.voisinGauche      = moi;
                System.out.println("JOIN: noeud " + monID +
                        " insere entre " + curseurP.monID + " et " + droitP.monID);
                return;
            }
            curseur = curseurP.voisinDroit;

            // Sécurité : on a fait le tour complet sans trouver
            if (curseur == contact) {
                // Se mettre juste avant le contact (dernier recours)
                MonProtocoleDHT gaucheP = (MonProtocoleDHT) contactP.voisinGauche.getProtocol(protocolID);
                this.voisinGauche        = contactP.voisinGauche;
                this.voisinDroit         = contact;
                gaucheP.voisinDroit      = moi;
                contactP.voisinGauche    = moi;
                System.out.println("JOIN: noeud " + monID + " insere en derniere position");
                return;
            }
        }
    }

    // Un noeud quitte l'anneau
    public void leave(int protocolID) {
        if (voisinGauche == null || voisinDroit == null) return;

        MonProtocoleDHT gaucheP = (MonProtocoleDHT) voisinGauche.getProtocol(protocolID);
        MonProtocoleDHT droitP  = (MonProtocoleDHT) voisinDroit.getProtocol(protocolID);

        // Relier les voisins entre eux, en sautant ce noeud
        gaucheP.voisinDroit = this.voisinDroit;
        droitP.voisinGauche = this.voisinGauche;

        System.out.println("LEAVE: noeud " + monID +
                " quitte | " + gaucheP.monID + " <-> " + droitP.monID);

        this.voisinGauche = null;
        this.voisinDroit  = null;
    }

    // Vérifie si "id" se place entre "gauche" et "droit" dans l'anneau
    private boolean estEntre(long gauche, long droit, long id) {
        if (gauche < droit) {
            return id > gauche && id < droit;
        } else {
            // Cas où on passe par 0 (wrap-around de l'anneau)
            return id > gauche || id < droit;
        }
    }

    private long getVoisinID(Node voisin, int protocolID) {
        if (voisin == null) return -1;
        MonProtocoleDHT p = (MonProtocoleDHT) voisin.getProtocol(protocolID);
        return p.monID;
    }

    @Override
    public void nextCycle(Node node, int protocolID) {
        System.out.println("  Noeud " + monID +
                " | Gauche: " + getVoisinID(voisinGauche, protocolID) +
                " | Droit: "  + getVoisinID(voisinDroit,  protocolID));
    }

    @Override
    public Object clone() {
        try {
            MonProtocoleDHT clone = (MonProtocoleDHT) super.clone();
            clone.voisinGauche = null;
            clone.voisinDroit  = null;
            return clone;
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }
}