# Personal reflection

Det här projektet har varit väldigt lärorikt för mig eftersom jag har fått jobba med hela processen från planering till färdig deployment.
I början tänkte jag mest att målet var att få allt att fungera, men under arbetets gång märkte jag att jag också lärde mig mycket om hur ett större projekt behöver planeras och byggas upp på ett bra sätt.
Jag tycker att en av de största sakerna jag tar med mig är att det inte räcker att bara skriva kod, utan man behöver också förstå strukturen bakom och hur alla delar hänger ihop.
Jag började med backend och skrev först ner mina tankar i `plan.md`. Där försökte jag planera ungefär hur backend skulle vara uppbyggd och hur funktionerna skulle fungera tillsammans.
Jag använde Claude som hjälp i planeringen för att få idéer och struktur, men jag behövde ändå själv tänka igenom vad som faktiskt passade mitt projekt.
Det var nyttigt eftersom det gjorde att jag inte gick in i kodandet helt utan riktning. Databasen satte jag upp själv, och det var också en viktig del för mig eftersom jag då fick bättre förståelse för hur backend och databasen kopplas ihop i praktiken.
När backendplaneringen var klar gick jag vidare till frontend. Där använde jag också Claude som stöd för att planera upplägget.
Det hjälpte mig att få en tydligare bild av hur gränssnittet skulle se ut och vad som behövde finnas med. Jag märkte att planeringen gjorde stor skillnad, eftersom det blev lättare att hålla ordning på arbetet när jag senare började bygga funktionerna.
Själva kodandet av både backend och frontend gjorde jag mycket med hjälp av AI och vibe coding. Det gjorde att jag kunde komma framåt snabbare och testa lösningar steg för steg.
Samtidigt märkte jag att det inte bara handlar om att få fram kod. Jag behövde verkligen läsa igenom det som genererades, förstå hur det fungerade och ibland ändra delar så att det passade mitt projekt bättre. 
För mig blev det därför både ett sätt att spara tid och ett sätt att lära mig mer. Ett problem som jag särskilt minns var att registreringsnumret inte visades i frontend. Först trodde jag att felet låg där, men efter att ha undersökt det mer förstod jag att informationen inte skickades hela vägen från backend.
Då behövde jag arbeta med `ListingResponse` DTO och även justera fler delar i backend så att registreringsnumret faktiskt följde med genom de olika lagren och kom ut i API-responsen. När det till slut fungerade fick jag en tydligare förståelse för hur viktigt det är att data följer rätt väg genom hela systemet.
En annan viktig del som jag gjorde själv var att sätta upp `GitHub Actions` med CI/CD pipelines. Det var utmanande men också väldigt nyttigt, eftersom jag fick bättre förståelse för hur man kan automatisera test och deployment. Det gjorde att projektet kändes mer komplett och mer likt hur man arbetar i riktiga utvecklingsprojekt.
Deployment-delen till Railway var också en stor lärdom för mig. Där behövde jag inte bara få upp projektet, utan också förstå hur olika miljövariabler och tjänster hänger ihop i en riktig driftmiljö. Jag satte själv upp backend servicevariabler, frontendvariabler, MySQL och volume.
Det som var extra utmanande var att frontend först inte fungerade som den skulle i Railway. Efter felsökning kom jag fram till att jag behövde ändra i frontendens Dockerfile och lägga till:
```java
ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
```
När jag gjorde det kunde frontend använda rätt API-basadress under buildprocessen, och då fungerade deploymenten som tänkt. Den delen lärde mig att problem i deployment inte alltid handlar om själva koden, utan ofta om konfiguration, miljövariabler och hur containern byggs upp.
Just därför blev deployment-delen extra värdefull för mig, eftersom jag fick en mer verklig bild av vad som krävs för att få ett projekt att fungera utanför den lokala utvecklingsmiljön.
Sammanfattningsvis känner jag att projektet har utvecklat mig både tekniskt och praktiskt. Jag har lärt mig mer om fullstackutveckling, deployment och CI/CD, men också om hur jag kan använda AI som stöd utan att släppa mitt eget ansvar för att förstå, granska och förbättra det jag bygger.