package com.bcs.manage.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "talento_celula")
@Getter @Setter 
public class TalentoCelula {
    @embeddedId
    private TalentocelulaId id;

    @manyToOne(fetch = FetchType.LAZY)
    @MapsId("id_celula")
    @JoinColumn(name = "id_celula", nullable = false)
    private Celula celula;

    @manyToOne(fetch = FetchType.LAZY)
    @MapsId("id_talento")
    @JoinColumn(name = "id_talento", nullable = false)
    private Talento talento;
    
}
