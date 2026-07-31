package com.napier.devops;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AppTest
{
    private static App app;

    @BeforeAll
    static void init()
    {
        app = new App();
    }

    @Test
    void printCountriesNull()
    {
        app.printCountries(null);
    }

    @Test
    void printCountriesEmpty()
    {
        ArrayList<Country> countries = new ArrayList<Country>();
        app.printCountries(countries);
        assertEquals(0, countries.size());
    }

    @Test
    void printCitiesContainsNull()
    {
        ArrayList<City> cities = new ArrayList<City>();
        cities.add(null);
        app.printCities(cities);
        assertEquals(1, cities.size());
    }

    @Test
    void printCapitalCitiesEmpty()
    {
        ArrayList<CapitalCity> capitals = new ArrayList<CapitalCity>();
        app.printCapitalCities(capitals);
        assertEquals(0, capitals.size());
    }

    @Test
    void printPopulationReportsNull()
    {
        app.printPopulationReports(null);
    }

    @Test
    void topNCitiesRejectsZero()
    {
        ArrayList<City> cities = app.getTopNCities(0);
        assertNotNull(cities);
        assertEquals(0, cities.size());
    }

    @Test
    void percentageCalculatedCorrectly()
    {
        assertEquals(60.0, app.getPercentage(600, 1000), 0.001);
        assertEquals(40.0, app.getPercentage(400, 1000), 0.001);
    }

    @Test
    void percentageHandlesZeroPopulation()
    {
        assertEquals(0.0, app.getPercentage(0, 0), 0.001);
    }

    @Test
    void countryFieldsStoreValues()
    {
        Country country = new Country();
        country.code = "GBR";
        country.name = "United Kingdom";
        country.population = 59623400;

        assertEquals("GBR", country.code);
        assertEquals("United Kingdom", country.name);
        assertEquals(59623400, country.population);
    }
}
