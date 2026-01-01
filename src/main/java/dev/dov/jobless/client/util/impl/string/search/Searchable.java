package dev.dov.jobless.client.util.impl.string.search;

import java.util.List;

public interface Searchable {

    List<String> getSearchableFields();

    default List<Searchable> getNestedSearchableFields() {
        return List.of();
    }

    default Searchable getParent(){
        return null;
    }
}
