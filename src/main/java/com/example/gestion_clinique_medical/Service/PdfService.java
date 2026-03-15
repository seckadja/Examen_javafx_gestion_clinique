package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.Facture;
import com.example.gestion_clinique_medical.Models.Consultation;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PdfService {

    public void genererFacturePDF(Facture f) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream("Facture_" + f.getNumero() + ".pdf"));
            document.open();


            try {
                Image logo = Image.getInstance("src/main/resources/images/LogoClinique-removebg-preview.png");
                logo.scaleToFit(70, 70);
                document.add(logo);
            } catch (Exception e) {
                System.out.println("Logo non trouvé.");
            }

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            Paragraph titre = new Paragraph("CLINIQUE MÉDICALE POLYCLINIQUE DE L'AMITIÉ", fontTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            document.add(titre);
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Facture N°: " + f.getNumero()));
            document.add(new Paragraph("Patient: " + f.getConsultation().getPatient().getPrenom() + " " + f.getConsultation().getPatient().getNom()));
            document.add(new Paragraph("Date: " + f.getDateEmission().toString()));
            document.add(new Paragraph("\n"));


            PdfPTable table = new PdfPTable(3); // Changé de 2 à 3
            table.setWidthPercentage(100);


            table.addCell(new PdfPCell(new Phrase("Description", fontBold)));
            table.addCell(new PdfPCell(new Phrase("Prix Unitaire", fontBold)));
            table.addCell(new PdfPCell(new Phrase("Remise Effectuée", fontBold)));


            double montantRemise = f.getConsultation().getPrixConsultation() - f.getMontantTotal();


            table.addCell("Consultation Médicale");
            table.addCell(f.getConsultation().getPrixConsultation() + " FCFA");
            table.addCell(montantRemise + " FCFA");

            document.add(table);


            Paragraph total = new Paragraph("\nTOTAL NET À PAYER : " + f.getMontantTotal() + " FCFA", fontBold);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            document.close();

        } catch (Exception e) {
            System.err.println("Erreur lors de la génération du PDF : " + e.getMessage());
        }
    }
    public void genererOrdonnancePDF(Consultation c) {
        Document document = new Document();
        try {

            PdfWriter.getInstance(document, new FileOutputStream("Ordonnance_" + c.getPatient().getNom() + ".pdf"));
            document.open();
            try {
                Image logo = Image.getInstance("src/main/resources/images/LogoClinique-removebg-preview.png");
                logo.scaleToFit(70, 70);
                document.add(logo);
            } catch (Exception e) {
                System.out.println("Logo non trouvé, on continue sans.");
            }

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLUE);
            Font fontSousTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 12);


            Paragraph clinique = new Paragraph("CLINIQUE MÉDICALE POLYCLINIQUE DE L'AMITIÉ \n", fontTitre);
            clinique.setAlignment(Element.ALIGN_CENTER);
            document.add(clinique);

            document.add(new Paragraph("Service de Consultations Externes", fontNormal));
            document.add(new Paragraph("Dakar, Sénégal\n", fontNormal));
            document.add(new Paragraph("------------------------------------------------------------------\n\n"));


            Paragraph titreDoc = new Paragraph("ORDONNANCE MÉDICALE\n\n", fontSousTitre);
            titreDoc.setAlignment(Element.ALIGN_CENTER);
            document.add(titreDoc);


            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            document.add(new Paragraph("Date : " + c.getDateHeure().format(formatter), fontNormal));
            document.add(new Paragraph("Patient : " + c.getPatient().getPrenom() + " " + c.getPatient().getNom(), fontNormal));
            document.add(new Paragraph("Médecin : Dr. " + c.getMedecin().getPrenom() + " " + c.getMedecin().getNom(), fontNormal));
            document.add(new Paragraph("\n"));


            document.add(new Paragraph("PRESCRIPTION :", fontSousTitre));
            document.add(new Paragraph("\n" + c.getPrescription(), fontNormal));

            document.add(new Paragraph("\n\n\n"));


            Paragraph signature = new Paragraph("Signature et Cachet du Médecin", fontNormal);
            signature.setAlignment(Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}