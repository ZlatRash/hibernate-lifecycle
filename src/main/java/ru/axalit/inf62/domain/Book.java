package ru.axalit.inf62.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "books")
@NamedEntityGraph(name = "Book.authors", attributeNodes = @NamedAttributeNode("authors"))
@NamedEntityGraph(name = "Book.authors-categories",
        attributeNodes = {
                @NamedAttributeNode("authors"),
                @NamedAttributeNode("categories"),
        })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @ManyToMany(fetch = FetchType.LAZY)
    private List<Author> authors;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Category> categories;

//    @ManyToMany(fetch = FetchType.LAZY)
//    @Fetch(FetchMode.SUBSELECT)
//    private List<Author> authors;

//    @ManyToMany(fetch = FetchType.LAZY)
//    @Fetch(FetchMode.SELECT)
//    private Set<Category> categories;
}