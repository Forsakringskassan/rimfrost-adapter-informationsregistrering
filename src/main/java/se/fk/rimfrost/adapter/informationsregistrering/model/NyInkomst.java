package se.fk.rimfrost.adapter.informationsregistrering.model;

import jakarta.annotation.Nullable;
import java.time.LocalDate;

/**
 * En inkomst som ska skapas. Id och version sätts av tjänsten. Subtypen avgör inkomstens typ.
 */
public sealed

interface NyInkomst
permits NyInkomstAvTjanst, NyInkomstAvKapital, NyInkomstAvNaringsverksamhet
{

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
