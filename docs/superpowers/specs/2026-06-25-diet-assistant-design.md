# Chronic Disease Diet Assistant Design

## Goal

Build a Java Spring Boot web application for chronic disease diet recommendations. Users select one or more conditions, enter common checkup indicators, and receive dietary restrictions, practical principles, and a seven-day meal template.

## Scope

The first version supports diabetes, hypertension, hyperlipidemia, and hyperuricemia/gout. Multiple conditions can be selected at the same time; recommendations are merged and deduplicated.

## Architecture

- Spring MVC controller renders the input form and result page.
- Thymeleaf template provides the interactive page.
- A rule-based Java service evaluates indicators and selected diseases.
- MyBatis persists recommendation records to MySQL.
- SQL schema is provided in `src/main/resources/schema.sql`.

## Data Flow

1. User opens `/`.
2. User submits selected diseases and indicators.
3. Controller validates and normalizes the form.
4. Recommendation service generates warnings, restrictions, allowed foods, principles, and weekly meals.
5. Mapper saves the request and generated result to MySQL.
6. Result appears on the same page.

## Medical Safety

The application clearly states that recommendations are for dietary reference only and do not replace medical advice. It avoids medication advice and emergency diagnosis.

## Testing

Service tests verify multi-disease recommendation merging and indicator-triggered warnings without requiring a running MySQL instance.
