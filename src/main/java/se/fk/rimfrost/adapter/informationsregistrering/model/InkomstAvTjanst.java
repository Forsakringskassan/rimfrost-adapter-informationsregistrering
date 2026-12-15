package se.fk.rimfrost.adapter.informationsregistrering.model;

import org.immutables.value.Value;
import java.util.List;

@Value.Immutable
public non-sealed interface InkomstAvTjanst extends Inkomst
{
   List<Periodisering> periodiseringar();
}
