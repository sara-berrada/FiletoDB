package com.edi;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

public class FileProcessor {

    private final Path input = Paths.get("input");
    private final Path output = Paths.get("output");
    private final Path errors = Paths.get("errors");

    private final FileReaderService reader = new FileReaderService();
    private final ProduitDao dao = new ProduitDao();

    public FileProcessor() {
        try {
            Files.createDirectories(input);
            Files.createDirectories(output);
            Files.createDirectories(errors);
        } catch (IOException e) {
            throw new RuntimeException("Création des dossiers impossible", e);
        }
    }

    public ProduitDao getDao() { return dao; }
    public Path getErrorsDir() { return errors; }

    /** Traite tous les fichiers présents dans input. Retourne le nombre de fichiers traités. */
    public int processAll() {
        List<Path> files;
        try {
            files = reader.findJsonFiles(input);
        } catch (IOException e) {
            System.err.println("Lecture du dossier input impossible : " + e.getMessage());
            return 0;
        }
        for (Path file : files) {
            processOne(file);
        }
        return files.size();
    }

    private void processOne(Path file) {
        try {
            List<Produit> produits = reader.parse(file);   // étape 2
            dao.saveAll(produits);                          // étape 3
            move(file, output);                             // étape 4 : succès
            System.out.println("[OK] " + file.getFileName() + " -> output (" + produits.size() + " produits)");
        } catch (Exception e) {                             // MalFormedFileException ou SQLException
            System.err.println("[ERREUR] " + file.getFileName() + " : " + e.getMessage());
            move(file, errors);                             // étape 4 : échec
        }
    }

    private void move(Path file, Path targetDir) {
        try {
            Path target = targetDir.resolve(file.getFileName());
            if (Files.exists(target)) {                     // évite d'écraser un fichier du même nom
                target = targetDir.resolve(System.currentTimeMillis() + "_" + file.getFileName());
            }
            Files.move(file, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Déplacement impossible : " + e.getMessage(), e);
        }
    }
}
