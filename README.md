# rimfrost-adapter-informationsregistrering

Adapter för integration med service Informationsregistrering, enligt
`rimfrost-service-informationsregistrering-openapi`.

Adaptern har egna DTO:er i `se.fk.rimfrost.adapter.informationsregistrering.model` och mappar dem till
och från de genererade OpenAPI-modellerna. Anropande kod behöver inte bero på OpenAPI-modellerna.

## Operationer

`InformationsregistreringAdapter` läser bas-url:en från konfigurationen `informationsregistrering.api.base-url`.

| Metod                 | Anrop                                                                       |
|-----------------------|-----------------------------------------------------------------------------|
| `readIndivid`         | `GET /individ/{id}`                                                         |
| `createInkomst`       | `POST /individ/{individId}/inkomst`                                         |
| `updateInkomst`       | `PATCH /individ/{individId}/inkomst/{inkomstId}`                            |
| `createPeriodisering` | `POST /individ/{individId}/inkomst/{inkomstId}/periodisering`               |
| `updatePeriodisering` | `PATCH /individ/{individId}/inkomst/{inkomstId}/periodisering/{periodiseringId}` |

Alla skapande och uppdaterande anrop tar en `Informationsutbyteshandelse`.

`Inkomst` och `NyInkomst` är sealed interfaces. Subtypen (`...AvTjanst`, `...AvKapital`,
`...AvNaringsverksamhet`) avgör `typ` i API:et. Bara `InkomstAvTjanst` har periodiseringar.

I `InkomstPatch` och `PeriodiseringPatch` skickas inte fält som är `null`, och tjänsten lämnar dem
oförändrade. Det går alltså inte att nollställa ett fält, till exempel `tom`, via patch.

## Fel

Fel kastas som `InformationsregistreringException` med `ErrorType`:

- `NOT_FOUND`: status 404
- `BAD_REQUEST`: status 400
- `SERVICE_UNAVAILABLE`: tjänsten gick inte att nå
- `UNEXPECTED_ERROR`: övriga statuskoder eller tomt svar
