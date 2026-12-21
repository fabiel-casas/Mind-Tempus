package virtus.synergy.repository;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0004\b\u0006\u0010\u0007J\u0014\u0010\b\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n0\tH\u0016J\u0010\u0010\f\u001a\u0004\u0018\u00010\u000bH\u0096@\u00a2\u0006\u0002\u0010\rJ\u0016\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0096@\u00a2\u0006\u0002\u0010\u0011J\u001e\u0010\u0012\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0010H\u0096@\u00a2\u0006\u0002\u0010\u0016J\u001e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0019\u001a\u00020\u0010H\u0096@\u00a2\u0006\u0002\u0010\u001aJ\u001e\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u001c\u001a\u00020\u001dH\u0096@\u00a2\u0006\u0002\u0010\u001eJ\u0016\u0010\u001f\u001a\u00020\u00182\u0006\u0010\u000f\u001a\u00020\u0010H\u0096@\u00a2\u0006\u0002\u0010\u0011J\f\u0010 \u001a\u00020\u000b*\u00020!H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\""}, d2 = {"Lvirtus/synergy/repository/JournalRepositoryImpl;", "Lvirtus/synergy/repository/JournalRepository;", "journalDao", "Lvirtus/synergy/repository/data/db/JournalDao;", "clock", "Ljava/time/Clock;", "<init>", "(Lvirtus/synergy/repository/data/db/JournalDao;Ljava/time/Clock;)V", "observeEntries", "Lkotlinx/coroutines/flow/Flow;", "", "Lvirtus/synergy/repository/model/JournalEntry;", "getLastEntry", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getOrCreateEntry", "journalId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createEntry", "emotionLevel", "", "emoji", "(ILjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateNote", "", "note", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateNoteDocument", "document", "Lvirtus/synergy/repository/model/note/JournalNoteDocument;", "(Ljava/lang/String;Lvirtus/synergy/repository/model/note/JournalNoteDocument;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteEntry", "toDomain", "Lvirtus/synergy/repository/data/tables/JournalEntryTable;", "repository_debug"})
public final class JournalRepositoryImpl implements virtus.synergy.repository.JournalRepository {
    @org.jetbrains.annotations.NotNull()
    private final virtus.synergy.repository.data.db.JournalDao journalDao = null;
    @org.jetbrains.annotations.NotNull()
    private final java.time.Clock clock = null;
    
    public JournalRepositoryImpl(@org.jetbrains.annotations.NotNull()
    virtus.synergy.repository.data.db.JournalDao journalDao, @org.jetbrains.annotations.NotNull()
    java.time.Clock clock) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.Flow<java.util.List<virtus.synergy.repository.model.JournalEntry>> observeEntries() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getLastEntry(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.JournalEntry> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getOrCreateEntry(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.JournalEntry> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object createEntry(int emotionLevel, @org.jetbrains.annotations.NotNull()
    java.lang.String emoji, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.String> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object updateNote(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    java.lang.String note, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object updateNoteDocument(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    virtus.synergy.repository.model.note.JournalNoteDocument document, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object deleteEntry(@org.jetbrains.annotations.NotNull()
    java.lang.String journalId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final virtus.synergy.repository.model.JournalEntry toDomain(virtus.synergy.repository.data.tables.JournalEntryTable $this$toDomain) {
        return null;
    }
}