package com.elearning.elearning.services;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.Image;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Service
public class PdfService {
    
    public byte[] generateCredentialsPdf(String email, String password, 
                                        String teacherCode, String fullName, 
                                        String createdBy, LocalDateTime createdAt,
                                        String activationLink, String qrCodeLoginBase64, 
                                        String qrCodeActivationBase64, String specialization) {
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            
            document.open();
            
            // === EN-TÊTE ===
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph("IDENTIFIANTS ENSEIGNANT - PLATEFORME ELEARNING", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);
            
            // Ligne séparatrice
            document.add(new Chunk("\n"));
            
            // === INFORMATIONS PRINCIPALES ===
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
            
            // Tableau des informations personnelles
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(10f);
            infoTable.setSpacingAfter(20f);
            
            // Ajouter les informations
            addTableCell(infoTable, "Nom complet:", fullName, headerFont, contentFont);
            addTableCell(infoTable, "Email:", email, headerFont, contentFont);
            addTableCell(infoTable, "Mot de passe temporaire:", password, headerFont, contentFont);
            addTableCell(infoTable, "Code enseignant:", teacherCode, headerFont, contentFont);
            if (specialization != null && !specialization.isEmpty()) {
                addTableCell(infoTable, "Spécialisation:", specialization, headerFont, contentFont);
                addTableCell(infoTable, "", "", headerFont, contentFont); // cellule vide pour l'alignement
            }
            addTableCell(infoTable, "Créé par:", createdBy, headerFont, contentFont);
            addTableCell(infoTable, "Date de création:", 
                        createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), 
                        headerFont, contentFont);
            
            document.add(infoTable);
            
            // === LIEN D'ACTIVATION ===
            document.add(new Chunk("\n"));
            Font linkFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLUE);
            Paragraph linkTitle = new Paragraph("LIEN D'ACTIVATION :", linkFont);
            linkTitle.setSpacingAfter(5);
            document.add(linkTitle);
            
            Font linkContentFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            Paragraph linkParagraph = new Paragraph(activationLink, linkContentFont);
            linkParagraph.setSpacingAfter(15);
            document.add(linkParagraph);
            
            // === QR CODES ===
            document.add(new Chunk("\n"));
            Font qrFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.DARK_GRAY);
            Paragraph qrTitle = new Paragraph("QR CODES D'ACCÈS :", qrFont);
            qrTitle.setSpacingAfter(10);
            document.add(qrTitle);
            
            // Tableau pour les QR codes côte à côte
            PdfPTable qrTable = new PdfPTable(2);
            qrTable.setWidthPercentage(100);
            qrTable.setSpacingBefore(10f);
            qrTable.setSpacingAfter(20f);
            
            // QR Code de connexion
            if (qrCodeLoginBase64 != null && qrCodeLoginBase64.startsWith("data:image/png;base64,")) {
                String base64Image = qrCodeLoginBase64.substring("data:image/png;base64,".length());
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                Image qrLoginImage = Image.getInstance(imageBytes);
                qrLoginImage.scaleToFit(150, 150);
                qrLoginImage.setAlignment(Image.ALIGN_CENTER);
                
                PdfPCell qrLoginCell = new PdfPCell();
                qrLoginCell.setBorderWidth(1);
                qrLoginCell.setPadding(10);
                qrLoginCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrLoginCell.addElement(new Paragraph("QR Code Connexion", 
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK)));
                qrLoginCell.addElement(qrLoginImage);
                qrLoginCell.addElement(new Paragraph("Scan pour connexion rapide", 
                    FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)));
                
                qrTable.addCell(qrLoginCell);
            } else {
                PdfPCell emptyCell1 = new PdfPCell(new Paragraph("QR Code non disponible", 
                    FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.RED)));
                emptyCell1.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell1.setPadding(20);
                qrTable.addCell(emptyCell1);
            }
            
            // QR Code d'activation
            if (qrCodeActivationBase64 != null && qrCodeActivationBase64.startsWith("data:image/png;base64,")) {
                String base64Image = qrCodeActivationBase64.substring("data:image/png;base64,".length());
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                Image qrActivationImage = Image.getInstance(imageBytes);
                qrActivationImage.scaleToFit(150, 150);
                qrActivationImage.setAlignment(Image.ALIGN_CENTER);
                
                PdfPCell qrActivationCell = new PdfPCell();
                qrActivationCell.setBorderWidth(1);
                qrActivationCell.setPadding(10);
                qrActivationCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrActivationCell.addElement(new Paragraph("QR Code Activation", 
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK)));
                qrActivationCell.addElement(qrActivationImage);
                qrActivationCell.addElement(new Paragraph("Scan pour activation", 
                    FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)));
                
                qrTable.addCell(qrActivationCell);
            } else {
                PdfPCell emptyCell2 = new PdfPCell(new Paragraph("QR Code non disponible", 
                    FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.RED)));
                emptyCell2.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell2.setPadding(20);
                qrTable.addCell(emptyCell2);
            }
            
            document.add(qrTable);
            
            // === INSTRUCTIONS IMPORTANTES ===
            document.add(new Chunk("\n"));
            Font instructionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.RED);
            Paragraph instructions = new Paragraph("INSTRUCTIONS IMPORTANTES :", instructionFont);
            instructions.setSpacingAfter(10);
            document.add(instructions);
            
            // Liste des instructions
            Font listFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            
            com.itextpdf.text.List instructionList = new com.itextpdf.text.List(com.itextpdf.text.List.ORDERED);
            instructionList.setIndentationLeft(20);
            instructionList.add(new ListItem("Allez sur le lien d'activation ci-dessus ou scannez le QR Code d'activation", listFont));
            instructionList.add(new ListItem("Définissez votre nouveau mot de passe (minimum 6 caractères)", listFont));
            instructionList.add(new ListItem("Connectez-vous avec votre email et votre nouveau mot de passe", listFont));
            instructionList.add(new ListItem("Pour des connexions rapides, scannez le QR Code de connexion", listFont));
            instructionList.add(new ListItem("Conservez ce document en lieu sûr et ne partagez jamais vos identifiants", listFont));
            instructionList.add(new ListItem("Ce document contient des informations sensibles, détruisez-le après mémorisation", listFont));
            
            document.add(instructionList);
            
            // === PIED DE PAGE ===
            document.add(new Chunk("\n\n"));
            Paragraph footer = new Paragraph(
                "Document généré automatiquement par la plateforme eLearning\n" +
                "Date de génération: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n" +
                "© Plateforme eLearning - Tous droits réservés", 
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);
            
            // Numéro de page
            document.add(new Paragraph("\n"));
            Paragraph pageNum = new Paragraph(
                "Page 1/1", 
                FontFactory.getFont(FontFactory.HELVETICA, 7, BaseColor.LIGHT_GRAY)
            );
            pageNum.setAlignment(Element.ALIGN_RIGHT);
            document.add(pageNum);
            
            document.close();
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
        
        return baos.toByteArray();
    }
    
    private void addTableCell(PdfPTable table, String header, String content, 
                             Font headerFont, Font contentFont) {
        PdfPCell headerCell = new PdfPCell(new Phrase(header, headerFont));
        headerCell.setBorderWidth(1);
        headerCell.setPadding(5);
        headerCell.setBackgroundColor(new BaseColor(240, 240, 240));
        
        PdfPCell contentCell = new PdfPCell(new Phrase(content, contentFont));
        contentCell.setBorderWidth(1);
        contentCell.setPadding(5);
        
        table.addCell(headerCell);
        table.addCell(contentCell);
    }
    
    // Méthode simplifiée pour compatibilité
    public byte[] generateCredentialsPdf(String email, String password, 
                                        String teacherCode, String fullName, 
                                        String createdBy, LocalDateTime createdAt) {
        return generateCredentialsPdf(email, password, teacherCode, fullName, 
                                     createdBy, createdAt, "", "", "", "");
    }
}