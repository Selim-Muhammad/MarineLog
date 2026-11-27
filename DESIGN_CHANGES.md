# MarineLog — Design Changes

## Species Explorer and WoRMS Integration

Date: 26/11/2026

### 1. Scientific Name Display

Original design:
Species search results display common names.

Implemented design:
Users search by common name, but results display scientific
names, taxonomic groups and available authority information.

Reason:
The selected WoRMS search endpoint returns taxonomic records
without a dedicated common-name field. Scientific names
provide consistent species identification.

### 2. Accepted Taxonomic Names

The application resolves accepted scientific names where
available, removes duplicate AphiaIDs and excludes records
identified as extinct or not marine.

Reason:
This improves the relevance and consistency of search results.

### 3. Search Result Limit

The application retrieves the first page of WoRMS search
results, containing up to 50 records.

The interface explicitly communicates this limitation.

Reason:
This limits network requests and keeps search results
manageable. Group filtering operates on the retrieved records.

### 4. Sighting Form Prefill

The species details screen prefills the sighting form with
the selected scientific name rather than its common name.

Reason:
This maintains consistent identification between the species
explorer and locally stored sightings.

### 5. Partial Classification Fallback

If the full classification request fails, the application
uses available taxonomy information from the species record
and displays a warning that the classification is incomplete.

Reason:
Species details remain useful when only part of the API
response is available.

## Impact

Common-name searching, species discovery, classification,
local filtering and sighting creation remain supported.

The changes primarily concern data representation, search
scope and resilience to incomplete API responses.

## Change 6 — Native Android Per-App Language Management

**Date:** 27/11/2026

**Original Design:**

Use AppCompatDelegate.setApplicationLocales() to switch between English and Arabic.

**Implemented Design:**

Use Android's native LocaleManager API with locales_config.xml to manage the application's supported languages and persistent language selection.

**Reason for Change:**

MarineLog has a minimum SDK of 33, which supports native per-app language management. This approach avoids introducing an unnecessary AppCompat dependency or modifying the existing ComponentActivity architecture.

**Impact:**

The original functional requirements remain unchanged. Users can switch between English and Arabic, language preferences persist across application restarts, RTL layouts are supported and existing sightings remain unaffected.

**Verification:**

Language switching, persistence, RTL rendering and preservation of stored sightings were successfully verified through manual testing.

---