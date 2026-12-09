package com.martialartssystem.model.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Entity
@Table(
        name = "belt_ranks",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_belt_ranks_art_level", columnNames = {"martial_art_id", "level_order"})
        }
)
public class BeltRank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_art_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_belt_ranks_martial_art")
    )
    private MartialArt martialArt;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "color_hex", length = 20)
    private String colorHex;

    @Column(name = "level_order", nullable = false)
    private int levelOrder;

    @Column(name = "min_sessions_required", nullable = false)
    private int minSessionsRequired = 0;

    @Column(name = "min_months_required", nullable = false)
    private int minMonthsRequired = 0;

    @Column(name = "description", length = 500)
    private String description;

    public BeltRank() {
    }

    public BeltRank(MartialArt martialArt, String name, String colorHex, int levelOrder) {
        this.martialArt = martialArt;
        this.name = name;
        this.colorHex = colorHex;
        this.levelOrder = levelOrder;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MartialArt getMartialArt() {
        return martialArt;
    }

    public void setMartialArt(MartialArt martialArt) {
        this.martialArt = martialArt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public int getLevelOrder() {
        return levelOrder;
    }

    public void setLevelOrder(int levelOrder) {
        this.levelOrder = levelOrder;
    }

    public int getMinSessionsRequired() {
        return minSessionsRequired;
    }

    public void setMinSessionsRequired(int minSessionsRequired) {
        this.minSessionsRequired = minSessionsRequired;
    }

    public int getMinMonthsRequired() {
        return minMonthsRequired;
    }

    public void setMinMonthsRequired(int minMonthsRequired) {
        this.minMonthsRequired = minMonthsRequired;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        BeltRank other = (BeltRank) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return this instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BeltRank{id=" + id + ", name='" + name + "', levelOrder=" + levelOrder + '}';
    }
}
