package com.pluralsight.sneakerdrop;

import com.pluralsight.sneakerdrop.data.BrandRepository;
;
import com.pluralsight.sneakerdrop.data.SneakerRepository;
import com.pluralsight.sneakerdrop.models.Brand;
import com.pluralsight.sneakerdrop.models.Sneaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StartUpRunner implements CommandLineRunner {


    private final BrandRepository brandRepository;
    private final SneakerRepository sneakerRepository;

    @Autowired
    public StartUpRunner(BrandRepository brandRepository, SneakerRepository sneakerRepository) {
        this.brandRepository = brandRepository;
        this.sneakerRepository = sneakerRepository;
    }



    @Override
    public void run(String... args) throws Exception {
        seedData();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== Sneaker Drops ===");
            System.out.println("1) List all sneakers");
            System.out.println("2) Find by release year");
            System.out.println("3) Search by model");
            System.out.println("4) Find by maximum price");
            System.out.println("0) Quit");
            System.out.print("Choose: ");

            switch (scanner.nextInt()) {
                case 1 -> listSneakers();
                case 2 -> findByYear(scanner);
                case 3 -> findByModel(scanner);
                case 4 -> findByPrice(scanner);
                case 5 -> advSearch(scanner);
                case 6 -> viewById(scanner);
                case 7 -> addSneaker(scanner);
                case 8 -> updatePrice(scanner);
                case 9 -> deleteSneaker(scanner);
                case 0 -> running = false;
                default -> System.out.println("Unknown option.");
            }
        }

    }

    private void seedData() {
        if (brandRepository.count() == 0) {
            brandRepository.save (new Brand("Nike"));
            brandRepository.save (new Brand("Adidas"));
            brandRepository.save (new Brand("New Balance"));
            brandRepository.save (new Brand("Rick owens"));
            brandRepository.save (new Brand("Balenciaga"));
        }
        if (sneakerRepository.count() == 0) {
            sneakerRepository.save(new Sneaker("Jordan 4 oreos", 199.99, 2004));
            sneakerRepository.save(new Sneaker("Goe baskets", 899.99, 2015));
            sneakerRepository.save(new Sneaker("New balance 550", 89.99, 2010));
            sneakerRepository.save(new Sneaker("Suede Classic", 74.99, 1968));
            sneakerRepository.save(new Sneaker("Club C 85", 79.99, 1985));
            sneakerRepository.save(new Sneaker("Air Force 1", 109.99, 1982));
            sneakerRepository.save(new Sneaker("Gazelle", 99.99, 1968));
            sneakerRepository.save(new Sneaker("Dunk Low", 119.99, 1985));
        }
    }

    private void listSneakers() {
        System.out.println("You have " + sneakerRepository.count() + " sneakers:");
        for (Sneaker s : sneakerRepository.findAll()) {
            System.out.println(s.getId() + " - " + s.getModel() + " (" + s.getPrice() + ")");
        }
    }

    private void findByYear(Scanner scanner) {
        System.out.print("Year: ");
        int year = scanner.nextInt();
        for (Sneaker s : sneakerRepository.findByReleaseYear(year)) {
            System.out.println(s.getModel() + " (" + s.getReleaseYear() + ")");
        }
    }

    private void findByModel(Scanner scanner) {
        scanner.nextLine();
        System.out.print("Model contains: ");
        String text = scanner.nextLine();
        for (Sneaker s : sneakerRepository.findByModelContaining(text)) {
            System.out.println(s.getModel());
        }
    }

    private void findByPrice(Scanner scanner) {
        System.out.print("Maximum price: ");
        double max = scanner.nextDouble();
        for (Sneaker s : sneakerRepository.findByPriceLessThan(max)) {
            System.out.println(s.getModel() + " (" + s.getPrice() + ")");
        }
    }

    private void advSearch(Scanner scanner) {
        System.out.print("Maximum price: ");
        double maxPrice = scanner.nextDouble();
        System.out.print("Released on or after year: ");
        int minYear = scanner.nextInt();
        for (Sneaker sneaker : sneakerRepository.search(maxPrice, minYear)) {
            System.out.println(sneaker.getModel() + " (" + sneaker.getPrice() + "," + sneaker.getReleaseYear() + ")");
        }

    }

    private void viewById(Scanner scanner) {
        System.out.print("Sneaker ID: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElse(null);
        if (sneaker == null) {
            System.out.println("Sneaker with ID " + id + " not found.");
        }
        else {
            System.out.println(sneaker.getId() + " - " + sneaker.getModel() + " (" + sneaker.getPrice() + ")");
        }
    }

    private void addSneaker(Scanner scanner) {
        scanner.nextLine();
        System.out.print("Model: ");
        String model = scanner.nextLine();
        System.out.print("Price: ");
        double price = scanner.nextDouble();
        System.out.print("Release year: ");
        int year = scanner.nextInt();
        sneakerRepository.save(new Sneaker(model, price, year));
        System.out.println("Sneaker added!");


    }
    private void updatePrice(Scanner scanner) {
        System.out.print("Sneaker id: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No sneaker with id " + id));
        System.out.print("New price: ");
        sneaker.setPrice(scanner.nextDouble());
        sneakerRepository.save(sneaker);
        System.out.println("Updated!");
    }

    private void deleteSneaker(Scanner scanner) {
        System.out.print("Sneaker id: ");
        long id = scanner.nextLong();
        if (sneakerRepository.existsById(id)) {
            sneakerRepository.deleteById(id);
            System.out.println("Deleted.");
        } else {
            System.out.println("No sneaker with that id.");
        }
    }



}
