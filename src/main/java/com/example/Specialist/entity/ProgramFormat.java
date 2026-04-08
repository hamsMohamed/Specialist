package com.example.Specialist.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramFormat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore // لو مش عايز الـ ID يظهر في الـ JSON اللي راجع للـ Frontend
    private Long id;

    private String name;

    @Column(name = "icon", length = 500)
    private String icon;
    @ElementCollection
    @CollectionTable(
            name = "format_description",
            joinColumns = @JoinColumn(name = "program_format_id")
    )

    @Column(name = "description", length = 3000)
    private List<String> descriptionList = new ArrayList<>();

}
