package com.example.sosintervention;

// Hethi el classe Expert elli tmathel kol intervenant (ouvrier / expert) fi l'annuaire SOS Intervention
public class Expert {

    // Les attributs el kol elli matloubin fi l'enonce mta3 el mini-projet
    private String nom;
    private String specialite;
    private double tarifHoraire; // Soum el se3a bel Dinar Tounsi (DT)
    private String telephone;
    private String email;
    private double latitude;     // Coordonnee GPS latitude
    private double longitude;    // Coordonnee GPS longitude
    private boolean estDisponible; // True ken disponible tawa, false ken mouch fadhii
    private int iconeResId;      // Reference mta3 l'icone fi res/drawable

    // Constructeur kemel bech nasn3ou objet Expert b kol les informations mte3ou
    public Expert(String nom, String specialite, double tarifHoraire, String telephone,
                  String email, double latitude, double longitude,
                  boolean estDisponible, int iconeResId) {
        // N7ottou el 9iyam fi les attributs mta3 l'objet
        this.nom = nom;
        this.specialite = specialite;
        this.tarifHoraire = tarifHoraire;
        this.telephone = telephone;
        this.email = email;
        this.latitude = latitude;
        this.longitude = longitude;
        this.estDisponible = estDisponible;
        this.iconeResId = iconeResId;
    }

    // Getter w Setter mta3 l'isem (nom)
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    // Getter w Setter mta3 el specialite
    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    // Getter w Setter mta3 soum el se3a bel DT (tarifHoraire)
    public double getTarifHoraire() {
        return tarifHoraire;
    }

    public void setTarifHoraire(double tarifHoraire) {
        this.tarifHoraire = tarifHoraire;
    }

    // Getter w Setter mta3 noumrou el telifoun
    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    // Getter w Setter mta3 l'adresse email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter w Setter mta3 latitude GPS
    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    // Getter w Setter mta3 longitude GPS
    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    // Getter w Setter mta3 el disponibilite (boolean)
    public boolean isEstDisponible() {
        return estDisponible;
    }

    public void setEstDisponible(boolean estDisponible) {
        this.estDisponible = estDisponible;
    }

    // Getter w Setter mta3 reference l'icone drawable
    public int getIconeResId() {
        return iconeResId;
    }

    public void setIconeResId(int iconeResId) {
        this.iconeResId = iconeResId;
    }
}
