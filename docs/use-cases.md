# Use Cases

## Generate country report

**Actor:** Reporting officer  
**Precondition:** The world database is available.

1. The reporting officer selects the country report.
2. The system reads country and capital data.
3. The system orders the countries by population.
4. The system displays code, name, continent, region, population and capital.

## Generate city report

**Actor:** Reporting officer  
**Precondition:** The world database is available.

1. The reporting officer selects the city report.
2. The system reads city and country data.
3. The system orders the cities by population.
4. The system displays name, country, district and population.

## Generate capital-city report

**Actor:** Reporting officer  
**Precondition:** The world database is available.

1. The reporting officer selects the capital-city report.
2. The system reads capital-city and country data.
3. The system orders the capital cities by population.
4. The system displays name, country and population.

## Generate top N city report

**Actor:** Reporting officer  
**Precondition:** The world database is available.

1. The reporting officer selects the top N city report.
2. The reporting officer enters a positive value for N.
3. The system retrieves the N largest cities.
4. The system displays name, country, district and population.

## Generate country population report

**Actor:** Reporting officer  
**Precondition:** The world database is available.

1. The reporting officer selects the country population report.
2. The system reads the total population for each country.
3. The system totals the population living in recorded cities.
4. The system calculates the population not living in recorded cities.
5. The system calculates the city and non-city percentages.
6. The system displays the report in population order.
