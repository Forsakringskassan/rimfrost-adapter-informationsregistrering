package se.fk.rimfrost.adapter.informationsregistrering;

import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableFysiskPerson;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableIndivid;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInformationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvKapital;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvNaringsverksamhet;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutableInkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.ImmutablePeriodisering;
import se.fk.rimfrost.adapter.informationsregistrering.model.Individ;
import se.fk.rimfrost.adapter.informationsregistrering.model.Informationsutbyteshandelse;
import se.fk.rimfrost.adapter.informationsregistrering.model.InkomstAvTjanst;
import se.fk.rimfrost.adapter.informationsregistrering.model.Periodisering;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class TestData
{
   public static final UUID INDIVID_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");

   public static final UUID INKOMST_TJANST_ID = UUID.fromString("22222222-2222-4222-8222-222222222221");

   public static final UUID INKOMST_KAPITAL_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");

   public static final UUID INKOMST_NARINGSVERKSAMHET_ID = UUID.fromString("22222222-2222-4222-8222-222222222223");

   public static final UUID PERIODISERING_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");

   public static final String HANDELSE_JSON = """
         {
           "id": "44444444-4444-4444-8444-444444444444",
           "handelsedatum": "2026-12-01T10:15:30+01:00",
           "handelsestatus": "55555555-5555-4555-8555-555555555555",
           "mottagare": "66666666-6666-4666-8666-666666666666",
           "externreferensId": "77777777-7777-4777-8777-777777777777",
           "uppgiftslamnandeTypId": "88888888-8888-4888-8888-888888888888",
           "kanaltypId": "99999999-9999-4999-8999-999999999999",
           "orsak": "Arbetsgivardeklaration"
         }""";

   public static final String PERIODISERING_JSON = """
         {
           "id": "33333333-3333-4333-8333-333333333333",
           "version": 1,
           "from": "2026-01-01",
           "tom": "2026-01-31",
           "summaForPeriod": 35000.0
         }""";

   public static final String INKOMST_AV_TJANST_JSON = """
         {
           "typ": "TJANST",
           "id": "22222222-2222-4222-8222-222222222221",
           "version": 2,
           "belopp": 420000.0,
           "datum": "2026-01-25",
           "from": "2026-01-01",
           "tom": "2026-12-31",
           "beskrivning": "Lön",
           "periodiseringar": [ %s ]
         }""".formatted(PERIODISERING_JSON);

   public static final String INDIVID_JSON = """
         {
           "id": "11111111-1111-4111-8111-111111111111",
           "fysiskPerson": {
             "pnr": "199001012384",
             "fornamn": "Anna",
             "efternamn": "Andersson",
             "kon": "K",
             "inkomster": [
               %s,
               {
                 "typ": "KAPITAL",
                 "id": "22222222-2222-4222-8222-222222222222",
                 "version": 1,
                 "belopp": 1200.5,
                 "datum": "2026-03-15",
                 "from": "2026-03-15"
               },
               {
                 "typ": "NARINGSVERKSAMHET",
                 "id": "22222222-2222-4222-8222-222222222223",
                 "version": 1,
                 "belopp": 80000.0,
                 "datum": "2026-06-30",
                 "from": "2026-01-01",
                 "beskrivning": "Enskild firma"
               }
             ]
           }
         }""".formatted(INKOMST_AV_TJANST_JSON);

   public static Informationsutbyteshandelse createHandelse()
   {
      return ImmutableInformationsutbyteshandelse.builder()
            .id(UUID.fromString("44444444-4444-4444-8444-444444444444"))
            .handelsedatum(OffsetDateTime.parse("2026-12-01T10:15:30+01:00"))
            .handelsestatus(UUID.fromString("55555555-5555-4555-8555-555555555555"))
            .mottagare(UUID.fromString("66666666-6666-4666-8666-666666666666"))
            .externreferensId(UUID.fromString("77777777-7777-4777-8777-777777777777"))
            .uppgiftslamnandeTypId(UUID.fromString("88888888-8888-4888-8888-888888888888"))
            .kanaltypId(UUID.fromString("99999999-9999-4999-8999-999999999999"))
            .orsak("Arbetsgivardeklaration")
            .build();
   }

   public static Periodisering createPeriodisering()
   {
      return ImmutablePeriodisering.builder()
            .id(PERIODISERING_ID)
            .version(1)
            .from(LocalDate.parse("2026-01-01"))
            .tom(LocalDate.parse("2026-01-31"))
            .summaForPeriod(35000.0)
            .build();
   }

   public static InkomstAvTjanst createInkomstAvTjanst()
   {
      return ImmutableInkomstAvTjanst.builder()
            .id(INKOMST_TJANST_ID)
            .version(2)
            .belopp(420000.0)
            .datum(LocalDate.parse("2026-01-25"))
            .from(LocalDate.parse("2026-01-01"))
            .tom(LocalDate.parse("2026-12-31"))
            .beskrivning("Lön")
            .periodiseringar(List.of(createPeriodisering()))
            .build();
   }

   public static Individ createIndivid()
   {
      return ImmutableIndivid.builder()
            .id(INDIVID_ID)
            .fysiskPerson(ImmutableFysiskPerson.builder()
                  .pnr("199001012384")
                  .fornamn("Anna")
                  .efternamn("Andersson")
                  .kon("K")
                  .inkomster(List.of(
                        createInkomstAvTjanst(),
                        ImmutableInkomstAvKapital.builder()
                              .id(INKOMST_KAPITAL_ID)
                              .version(1)
                              .belopp(1200.5)
                              .datum(LocalDate.parse("2026-03-15"))
                              .from(LocalDate.parse("2026-03-15"))
                              .build(),
                        ImmutableInkomstAvNaringsverksamhet.builder()
                              .id(INKOMST_NARINGSVERKSAMHET_ID)
                              .version(1)
                              .belopp(80000.0)
                              .datum(LocalDate.parse("2026-06-30"))
                              .from(LocalDate.parse("2026-01-01"))
                              .beskrivning("Enskild firma")
                              .build()))
                  .build())
            .build();
   }
}
