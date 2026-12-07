package net.zoungrana.modele;


public interface ITroncon {
    Site getDepart();

    Site getArrivee();

    double getDistance();

    double calculerCout(double poidsKg);
}
