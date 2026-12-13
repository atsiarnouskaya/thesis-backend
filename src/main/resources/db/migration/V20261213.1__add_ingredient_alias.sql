ALTER TABLE ingredients
    ADD COLUMN alias VARCHAR(255);

-- same rules as ProductAliasNormalizer: latin letters only, no digits, symbols or units
UPDATE ingredients
SET alias = COALESCE(
    NULLIF(
        TRIM(REGEXP_REPLACE(
            REGEXP_REPLACE(
                LOWER(TRANSLATE(name,
                    'ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜéèêëÉÈÊËáàâÁÀÂíîïÍÎÏôÔúùûÚÙÛçÇñÑčšžČŠŽ',
                    'acelnoszzACELNOSZZaouAOUeeeeEEEEaaaAAAiiiIIIoOuuuUUUcCnNcszCSZ')),
                '[^a-z]+', ' ', 'g'),
            '\m(kg|g|gr|dag|dkg|mg|l|ml|cl|dl|litr|litry|szt|sztuka|sztuki|sztuk|op|opak|opakowanie|opakowania|x)\M\s*', '', 'g')),
        ''),
    LOWER(TRIM(name)));

ALTER TABLE ingredients
    ALTER COLUMN alias SET NOT NULL;

CREATE INDEX ingredients_household_id_alias_idx ON ingredients (household_id, alias);
