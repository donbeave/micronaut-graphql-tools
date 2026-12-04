package example

interface IdentifiedSection {
    val id: String
}

interface Section : IdentifiedSection {
    val title: String
}
