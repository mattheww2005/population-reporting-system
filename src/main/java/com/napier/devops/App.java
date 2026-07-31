package com.napier.devops;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;

/** Population reporting application. */
public class App
{
    private Connection con = null;

    public static void main(String[] args)
    {
        App app = new App();

        String location = "localhost:3306";
        String username = "root";
        String password = "example";

        if (args.length >= 3)
        {
            location = args[0];
            username = args[1];
            password = args[2];
        }

        app.connect(location, username, password);

        if (args.length >= 4)
        {
            app.runCommand(args);
        }
        else
        {
            app.runMenu();
        }

        app.disconnect();
    }

    /** Connects to the MySQL world database. */
    public void connect(String location, String username, String password)
    {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e)
        {
            System.out.println("Could not load SQL driver");
            System.exit(-1);
        }

        int retries = 5;

        for (int i = 0; i < retries; ++i)
        {
            System.out.println("Connecting to database...");

            try
            {
                con = DriverManager.getConnection(
                        "jdbc:mysql://" + location
                                + "/world?allowPublicKeyRetrieval=true&useSSL=false"
                                + "&serverTimezone=UTC",
                        username,
                        password);

                System.out.println("Successfully connected");
                break;
            }
            catch (SQLException sqle)
            {
                System.out.println("Failed to connect to database attempt " + i);
                System.out.println(sqle.getMessage());

                try
                {
                    Thread.sleep(1000);
                }
                catch (InterruptedException ie)
                {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (con == null)
        {
            System.out.println("Could not connect to the database");
            System.exit(-1);
        }
    }

    /** Closes the database connection. */
    public void disconnect()
    {
        if (con != null)
        {
            try
            {
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println("Error closing connection to database");
            }
        }
    }

    /** Returns all countries ordered by population. */
    public ArrayList<Country> getAllCountries()
    {
        try
        {
            Statement stmt = con.createStatement();

            String strSelect =
                    "SELECT country.Code, country.Name, country.Continent, "
                    + "country.Region, country.Population, city.Name AS Capital "
                    + "FROM country "
                    + "LEFT JOIN city ON country.Capital = city.ID "
                    + "ORDER BY country.Population DESC";

            ResultSet rset = stmt.executeQuery(strSelect);
            ArrayList<Country> countries = new ArrayList<Country>();

            while (rset.next())
            {
                Country country = new Country();
                country.code = rset.getString("Code");
                country.name = rset.getString("Name");
                country.continent = rset.getString("Continent");
                country.region = rset.getString("Region");
                country.population = rset.getInt("Population");
                country.capital = rset.getString("Capital");
                countries.add(country);
            }

            return countries;
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
            System.out.println("Failed to get country report");
            return null;
        }
    }

    /** Returns all cities ordered by population. */
    public ArrayList<City> getAllCities()
    {
        try
        {
            Statement stmt = con.createStatement();

            String strSelect =
                    "SELECT city.Name, country.Name AS Country, "
                    + "city.District, city.Population "
                    + "FROM city "
                    + "JOIN country ON city.CountryCode = country.Code "
                    + "ORDER BY city.Population DESC";

            ResultSet rset = stmt.executeQuery(strSelect);
            return getCitiesFromResultSet(rset);
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
            System.out.println("Failed to get city report");
            return null;
        }
    }

    /** Returns all capital cities ordered by population. */
    public ArrayList<CapitalCity> getAllCapitalCities()
    {
        try
        {
            Statement stmt = con.createStatement();

            String strSelect =
                    "SELECT city.Name, country.Name AS Country, city.Population "
                    + "FROM country "
                    + "JOIN city ON country.Capital = city.ID "
                    + "ORDER BY city.Population DESC";

            ResultSet rset = stmt.executeQuery(strSelect);
            ArrayList<CapitalCity> capitals = new ArrayList<CapitalCity>();

            while (rset.next())
            {
                CapitalCity capital = new CapitalCity();
                capital.name = rset.getString("Name");
                capital.country = rset.getString("Country");
                capital.population = rset.getInt("Population");
                capitals.add(capital);
            }

            return capitals;
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
            System.out.println("Failed to get capital-city report");
            return null;
        }
    }

    /** Returns the top N cities ordered by population. */
    public ArrayList<City> getTopNCities(int number)
    {
        if (number <= 0)
        {
            System.out.println("N must be greater than zero");
            return new ArrayList<City>();
        }

        try
        {
            Statement stmt = con.createStatement();

            String strSelect =
                    "SELECT city.Name, country.Name AS Country, "
                    + "city.District, city.Population "
                    + "FROM city "
                    + "JOIN country ON city.CountryCode = country.Code "
                    + "ORDER BY city.Population DESC "
                    + "LIMIT " + number;

            ResultSet rset = stmt.executeQuery(strSelect);
            return getCitiesFromResultSet(rset);
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
            System.out.println("Failed to get top N city report");
            return null;
        }
    }

    /** Returns population totals for every country. */
    public ArrayList<PopulationReport> getCountryPopulationReports()
    {
        try
        {
            Statement stmt = con.createStatement();

            String strSelect =
                    "SELECT country.Name, country.Population, "
                    + "COALESCE(SUM(city.Population), 0) AS PopulationInCities, "
                    + "country.Population - COALESCE(SUM(city.Population), 0) "
                    + "AS PopulationNotInCities "
                    + "FROM country "
                    + "LEFT JOIN city ON country.Code = city.CountryCode "
                    + "GROUP BY country.Code, country.Name, country.Population "
                    + "ORDER BY country.Population DESC";

            ResultSet rset = stmt.executeQuery(strSelect);
            ArrayList<PopulationReport> reports =
                    new ArrayList<PopulationReport>();

            while (rset.next())
            {
                PopulationReport report = new PopulationReport();
                report.name = rset.getString("Name");
                report.population = rset.getLong("Population");
                report.populationInCities =
                        rset.getLong("PopulationInCities");
                report.populationNotInCities =
                        rset.getLong("PopulationNotInCities");
                reports.add(report);
            }

            return reports;
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
            System.out.println("Failed to get population report");
            return null;
        }
    }

    private ArrayList<City> getCitiesFromResultSet(ResultSet rset)
            throws SQLException
    {
        ArrayList<City> cities = new ArrayList<City>();

        while (rset.next())
        {
            City city = new City();
            city.name = rset.getString("Name");
            city.country = rset.getString("Country");
            city.district = rset.getString("District");
            city.population = rset.getInt("Population");
            cities.add(city);
        }

        return cities;
    }

    /** Prints a country report. */
    public void printCountries(ArrayList<Country> countries)
    {
        if (countries == null)
        {
            System.out.println("No countries");
            return;
        }

        System.out.println(String.format(
                "%-5s %-35s %-15s %-25s %-12s %-35s",
                "Code", "Name", "Continent", "Region", "Population", "Capital"));

        for (Country country : countries)
        {
            if (country == null)
            {
                continue;
            }

            System.out.println(String.format(
                    "%-5s %-35s %-15s %-25s %-12d %-35s",
                    country.code,
                    country.name,
                    country.continent,
                    country.region,
                    country.population,
                    country.capital == null ? "N/A" : country.capital));
        }
    }

    /** Prints a city report. */
    public void printCities(ArrayList<City> cities)
    {
        if (cities == null)
        {
            System.out.println("No cities");
            return;
        }

        System.out.println(String.format(
                "%-35s %-35s %-25s %-12s",
                "Name", "Country", "District", "Population"));

        for (City city : cities)
        {
            if (city == null)
            {
                continue;
            }

            System.out.println(String.format(
                    "%-35s %-35s %-25s %-12d",
                    city.name,
                    city.country,
                    city.district,
                    city.population));
        }
    }

    /** Prints a capital-city report. */
    public void printCapitalCities(ArrayList<CapitalCity> capitals)
    {
        if (capitals == null)
        {
            System.out.println("No capital cities");
            return;
        }

        System.out.println(String.format(
                "%-35s %-35s %-12s",
                "Name", "Country", "Population"));

        for (CapitalCity capital : capitals)
        {
            if (capital == null)
            {
                continue;
            }

            System.out.println(String.format(
                    "%-35s %-35s %-12d",
                    capital.name,
                    capital.country,
                    capital.population));
        }
    }

    /** Prints country population totals and percentages. */
    public void printPopulationReports(
            ArrayList<PopulationReport> reports)
    {
        if (reports == null)
        {
            System.out.println("No population reports");
            return;
        }

        System.out.println(String.format(
                "%-35s %-15s %-15s %-10s %-18s %-10s",
                "Country",
                "Population",
                "In Cities",
                "City %",
                "Not In Cities",
                "Non-city %"));

        for (PopulationReport report : reports)
        {
            if (report == null)
            {
                continue;
            }

            double cityPercentage = getPercentage(
                    report.populationInCities,
                    report.population);

            double nonCityPercentage = getPercentage(
                    report.populationNotInCities,
                    report.population);

            System.out.println(String.format(
                    "%-35s %-15d %-15d %-9.2f%% %-18d %-9.2f%%",
                    report.name,
                    report.population,
                    report.populationInCities,
                    cityPercentage,
                    report.populationNotInCities,
                    nonCityPercentage));
        }
    }

    /** Calculates a percentage while avoiding division by zero. */
    public double getPercentage(long value, long total)
    {
        if (total == 0)
        {
            return 0.0;
        }

        return ((double) value / total) * 100.0;
    }

    private void runMenu()
    {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Population Reporting System");
        System.out.println("1. All countries by population");
        System.out.println("2. All cities by population");
        System.out.println("3. All capital cities by population");
        System.out.println("4. Top N cities by population");
        System.out.println("5. Country population report");
        System.out.print("Choose a report: ");

        String choice = scanner.nextLine();

        if (choice.equals("1"))
        {
            printCountries(getAllCountries());
        }
        else if (choice.equals("2"))
        {
            printCities(getAllCities());
        }
        else if (choice.equals("3"))
        {
            printCapitalCities(getAllCapitalCities());
        }
        else if (choice.equals("4"))
        {
            System.out.print("Enter N: ");
            int number = Integer.parseInt(scanner.nextLine());
            printCities(getTopNCities(number));
        }
        else if (choice.equals("5"))
        {
            printPopulationReports(getCountryPopulationReports());
        }
        else
        {
            System.out.println("Invalid option");
        }
    }

    private void runCommand(String[] args)
    {
        String command = args[3];

        if (command.equalsIgnoreCase("countries"))
        {
            printCountries(getAllCountries());
        }
        else if (command.equalsIgnoreCase("cities"))
        {
            printCities(getAllCities());
        }
        else if (command.equalsIgnoreCase("capitals"))
        {
            printCapitalCities(getAllCapitalCities());
        }
        else if (command.equalsIgnoreCase("top-cities"))
        {
            if (args.length < 5)
            {
                System.out.println("Please provide N after top-cities");
                return;
            }

            printCities(getTopNCities(Integer.parseInt(args[4])));
        }
        else if (command.equalsIgnoreCase("country-population"))
        {
            printPopulationReports(getCountryPopulationReports());
        }
        else
        {
            System.out.println("Unknown report command");
        }
    }
}
