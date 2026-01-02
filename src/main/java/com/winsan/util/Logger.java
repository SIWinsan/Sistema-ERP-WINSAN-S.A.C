/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.util;

/**
 *
 * @author USER
 */
public class Logger {
    

//     
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGNETA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    
    
    
   public static void info(String msg){
       System.out.println(BLUE + "[INFO] " + RESET + msg );
       
   }
   
    public static void ok(String msg){
       System.out.println(GREEN + "[OK] " + RESET + msg );
       
   }
    
    
     public static void error(String msg){
       System.out.println(RED + "[ERROR] " + RESET  + msg);
       
   }
     
     
      public static void titulo(String msg ){
       System.out.println(YELLOW + "> " +RESET+  msg+ RESET);
       
   }
      
      public static void separador(){
          System.out.println(YELLOW +"------------------------------");
      }
      
      public static void numeral(){
          System.out.println("################################");
          
      }
      
      
}
