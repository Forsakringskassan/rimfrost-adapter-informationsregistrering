package se.fk.rimfrost.adapter.informationsregistrering.model;

import org.immutables.value.Value;
import java.time.LocalDate;

/**
 * En periodisering som ska skapas. Id och version sätts av tjänsten.
 */
@Value.Immutable
public interface NyPeriodisering
{
   LocalDate from();

   LocalDate tom();

   double summaForPeriod();
}
