package com.petshop;

import com.petshop.menu.MenuPrincipal;

/**
 * PetShop MongoDB - Sistema de Gerenciamento
 * Banco de Dados NoSQL - 5º Período - Sistemas de Informação
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║       PETSHOP - SISTEMA DE GERENCIAMENTO     ║");
        System.out.println("║            MongoDB + Java Console            ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        
        MenuPrincipal menu = new MenuPrincipal();
        menu.exibir();
    }
}
