package se.fk.rimfrost.adapter.informationsregistrering.model;

import jakarta.annotation.Nullable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Gemensam bastyp för inkomster. Subtypen motsvarar inkomstens typ i tjänsten.
 */
public sealed

interface Inkomst
permits InkomstAvTjanst, InkomstAvKapital, InkomstAvNaringsverksamhet
{

   UUID id();

   int version();

   double belopp();

   LocalDate datum();

   LocalDate from();

   /**
    * Saknas om perioden är tillsvidare.
    */
   @Nullable
   LocalDate tom();

   @Nullable
   String beskrivning();
}
