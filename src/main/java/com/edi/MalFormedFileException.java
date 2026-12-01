package com.edi;

//Exception NON contrôlée : levée quand le fichier reçu est mal formé.
//exception non controlee herite de runtimeexception
public class MalFormedFileException extends RuntimeException {
    //constructeur pour ecrire un  message clairen 
    public MalFormedFileException(String message) {
        super(message);
    }
    //constructeur pour garder l erreur d origine 
    public MalFormedFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
