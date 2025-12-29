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
    
   public static void info(String msg){
       System.out.println(" [INFO] " + msg);
       
   }
   
    public static void ok(String msg){
       System.out.println(" [OK] " + msg);
       
   }
    
    
     public static void error(String msg){
       System.out.println(" [ERROR] " + msg);
       
   }
     
     
      public static void titulo(String msg){
       System.out.println("> " + msg);
       
   }
      
      public static void separador(){
          System.out.println("------------------------------");
      }
      
      public static void numeral(){
          System.out.println("################################");
          
      }
      
      
}
