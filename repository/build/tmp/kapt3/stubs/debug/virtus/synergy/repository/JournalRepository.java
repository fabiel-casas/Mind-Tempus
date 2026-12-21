package virtus.synergy.repository;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001J\u0014\u0010\u0002\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\u00040\u0003H&J\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0005H\u00a6@\u00a2\u0006\u0002\u0010\u0007J\u0016\u0010\b\u001a\u00020\u00052\u0006\u0010\t\u001a\u00020\nH\u00a6@\u00a2\u0006\u0002\u0010\u000bJ\u001e\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\nH\u00a6@\u00a2\u0006\u0002\u0010\u0010J\u001e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0013\u001a\u00020\nH\u00a6@\u00a2\u0006\u0002\u0010\u0014J\u001e\u0010\u0015\u001a\u00020\u00122\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0016\u001a\u00020\u0017H\u00a6@\u00a2\u0006\u0002\u0010\u0018J\u0016\u0010\u0019\u001a\u00020\u00122\u0006\u0010\t\u001a\u00020\nH\u00a6@\u00a2\u0006\u0002\u0010\u000b\u00a8\u0006\u001a\u00c0\u0006\u0003"}, d2 = {"Lvirtus/synergy/repository/JournalRepository;", "", "observeEntries", "Lkotlinx/coroutines/flow/Flow;", "", "Lvirtus/synergy/repository/model/JournalEntry;", "getLastEntry", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getOrCreateEntry", "journalId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createEntry", "emotionLevel", "", "emoji", "(ILjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateNote", "", "note", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateNoteDocument", "document", "Lvirtus/synergy/repository/model/note/JournalNoteDocument;", "(Ljava/lang/String;Lvirtus/synergy/repository/model/note/JournalNoteDocument;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteEntry", "repository_debug"})
public abstract interface JournalRepository {
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<virtus.synergy.repository.model.JournalEntry>> observeEntries();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getLastEntry(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.JournalEntry> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getOrCreateEntry(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.JournalEntry> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object createEntry(int emotionLevel, @org.jetbrains.annotations.NotNull()
    java.lang.String emoji, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.String> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object updateNote(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    java.lang.String note, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object updateNoteDocument(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    virtus.synergy.repository.model.note.JournalNoteDocument document, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteEntry(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
}