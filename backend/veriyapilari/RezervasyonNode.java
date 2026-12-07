package backend.veriyapilari;

import backend.model.Rezervasyon;

public class RezervasyonNode {

    public Rezervasyon data;
    public RezervasyonNode next;

    public RezervasyonNode(Rezervasyon data) {
        this.data = data;
        this.next = null;
    }
}