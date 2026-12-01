package com.edi;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

//ouvrire le dossier input , reperer les fichiers .json

public class FileReaderService {

    private final ObjectMapper mapper = new ObjectMapper();

    /** Etape 1 : chercher les fichiers .json du dossier input. */
    public List<Path> findJsonFiles(Path inputDir) throws IOException {
        try (Stream<Path> s = Files.list(inputDir)) { //Files.list(inputDir)	Donne tout ce qui est dans le dossier
            return s.filter(Files::isRegularFile) //Files::isRegularFile	Ignore les sous-dossiers, garde seulement les fichiers
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .toList(); //met le resultat dans une list <path>
        }
    }
    //qst2 : lire le contenu et parser (transformer en objet java : une liste<produit>), lancer  qst0 si le contenu n est pas correct 
    //etape 1 la classe Produit 
    //Etape 2 : lire le contenu et parser en List<Produit> 
    public List<Produit> parse(Path file) {
        JsonNode root;
        try {
            root = mapper.readTree(Files.readString(file)); //Files.readString(file)	Lit tout le fichier comme un texte
            //transformer le texte en « arbre »
            //Si le texte n'est pas du JSON valide (par exemple bonjour), Jackson lance JsonProcessingException. On l'attrape et on lance notre erreur
        } catch (JsonProcessingException e) {
            throw new MalFormedFileException("JSON invalide : " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new MalFormedFileException("Lecture impossible : " + e.getMessage(), e);
        }
        // si ce n est pas une liste , ou si elle est vide , alors le fichier est mal forme 
        if (root == null || !root.isArray() || root.isEmpty()) {
            throw new MalFormedFileException("Le fichier doit contenir un tableau JSON non vide de produits");
        }

        List<Produit> produits = new ArrayList<>();
        int i = 0;
        for (JsonNode n : root) { //parcourir chaque produit 
            i++;
            //verifier les champs, si id ,nom,prix,ou description manque , le fichier est mal forme 
            if (!n.hasNonNull("id") || !n.get("id").canConvertToInt())
                throw new MalFormedFileException("Produit #" + i + " : 'id' manquant ou invalide");
            if (!n.hasNonNull("nom") || n.get("nom").asText().isBlank())
                throw new MalFormedFileException("Produit #" + i + " : 'nom' manquant");
            if (!n.hasNonNull("prix") || !n.get("prix").isNumber() || n.get("prix").asDouble() < 0)
                throw new MalFormedFileException("Produit #" + i + " : 'prix' manquant ou invalide");
            if (!n.hasNonNull("description"))
                throw new MalFormedFileException("Produit #" + i + " : 'description' manquante");
            //fabriquer le fichier Produit 
            produits.add(new Produit(
                    n.get("id").asInt(),
                    n.get("nom").asText(),
                    n.get("prix").asDouble(),
                    n.get("description").asText()));
        }
        return produits;
    }
}
//fichier .json
//   │  readString
//  ▼
//texte
//   │  readTree          (texte invalide ? → MalFormedFileException)
//   ▼
//arbre JSON
//   │  est-ce une liste ? (non ? → MalFormedFileException)
//   ▼
//pour chaque élément :
//   │  champs présents ?  (non ? → MalFormedFileException)
//   │  new Produit(...)
//   ▼
//List<Produit>