package apply;

import implement.ArrayDeque;
import refactor.EndlessLinkedList;
import refactor.StaticEndlessLinkedList;

import java.util.Iterator;
import java.util.Random;

public class Quackify implements StaticQuackify {
    private boolean playing;
    private StaticEndlessLinkedList<String> playlist;
    private Iterator<String> queue;
    private String currentSong;
    private Random randomGenerator;
    private String songOfLastOperation;
    private int locationOfLastOperation;
    private final implement.ArrayDeque<Integer> undoQueue;
    private final implement.ArrayDeque<Integer> redoQueue;
    private boolean lastOperationWasAnUndo;

    /**
     * Create instance of Quackify
     */
    public Quackify() {
        this.playing = false;
        this.playlist = new EndlessLinkedList<>();
        this.currentSong = "";
        this.undoQueue = new ArrayDeque<>();
        this.redoQueue = new ArrayDeque<>();
    }

    /**
     * Create instance of Quackify with random instantiator
      * @param rand random instantiator
     */
    public Quackify(Random rand) {
        this();
        this.randomGenerator = rand;
    }
    
    /**
     * Signifies a state change to start music playback.
     * <p>
     * This should start the playlist from the beginning, regardless of when it
     * was last stopped.
     *
     * @throws IllegalStateException if the playlist is empty, or already playing
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public void play() {
        if (this.playlist.size() == 0) {
            throw new IllegalStateException("Playlist is empty.");
        }
        this.playing = true;
        this.queue = this.playlist.iterator();
        this.currentSong = this.queue.next();
    }

    /**
     * Signifies a state change to stop music playback.
     *
     * @throws IllegalStateException if the playlist is empty or already stopped
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public void stop() {
        if (this.playlist.size() == 0 || !this.playing) {
            throw new IllegalStateException("Playlist is empty.");
        }
        this.playing = false;
    }

    /**
     * Gets the current playing status.
     *
     * @return {@code true} if music is playing, {@code false} otherwise
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public boolean isPlaying() {
        return this.playing;
    }

    /**
     * Returns a snapshot of the playlist.
     *
     * @return the playlist, as an in-order EndlessLinkedList
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public StaticEndlessLinkedList<String> getPlaylist() {
        return this.playlist;
    }

    /**
     * Retrieves the size of the playlist.
     *
     * @return the number of songs in the playlist.
     */
    @Override
    public int size() {
        return this.playlist.size();
    }

    /**
     * Retrieves the current song being played in the playlist.
     *
     * @return the current song playing in the playlist
     * @throws IllegalStateException if the playlist is in a stopped state
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public String currentSong() {
        if (!this.playing) {
            throw new IllegalStateException("Playlist is not playing.");
        }
        return this.currentSong;
    }

    /**
     * Iterates to the next song to play in the playlist.
     *
     * @return the next song in the playlist
     * @throws IllegalStateException if the playlist is in a stopped state
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public String nextSong() {
        if (!this.playing) {
            throw new IllegalStateException("Playlist is not playing.");
        }
        return this.queue.next();
    }

    /**
     * Adds a song to the top of the playlist.
     *
     * @param song the song to add to the playlist
     * @throws IllegalStateException    if the playlist is in a playing state
     * @throws IllegalArgumentException if {@code song} is {@code null} or an empty string
     * @implSpec {@code O(1)} runtime
     */
    @Override
    public void addSong(String song) {
        if (this.playing) {
            throw new IllegalStateException("Playlist is playing.");
        }
        if (song == null || song.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty.");
        }

        this.playlist.addFirst(song);
        this.undoQueue.addFirst(0);
        this.songOfLastOperation = song;

        if (this.lastOperationWasAnUndo) {
            this.redoQueue.clear();
        }
        this.lastOperationWasAnUndo = false;
    }

    /**
     * Removes the first occurrence of a song from the playlist by song.
     *
     * @param song the song to remove from the playlist
     * @throws IllegalStateException    if the playlist is in a playing state
     * @throws IllegalArgumentException if {@code song} is {@code null}
     * @throws IllegalArgumentException if {@code song} is {@code null} or an empty string
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public void removeSong(String song) {
        if (this.playing) {
            throw new IllegalStateException("Playlist is playing.");
        }
        if (song == null || song.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty.");
        }

        Iterator<String> tmpQueue = this.playlist.iterator();
        String current = tmpQueue.next();
        this.locationOfLastOperation = 0;
        while (!current.equals(song)) {
            current = tmpQueue.next();
            this.locationOfLastOperation++;
        }

        this.playlist.removeValue(song);
        this.undoQueue.addFirst(1);
        this.songOfLastOperation = song;

        if (this.lastOperationWasAnUndo) {
            this.redoQueue.clear();
        }
        this.lastOperationWasAnUndo = false;
    }

    /**
     * Reverses the playlist.
     *
     * @throws IllegalStateException if the playlist is empty or playing music
     * @implSpec <p> {@code O(n)} runtime
     * <p> {@code O(1)} auxiliary space
     */
    @Override
    public void reverse() {
        if (this.playlist.size() == 0 || this.playing) {
            throw new IllegalStateException("Playlist is playing or empty.");
        }

        this.playlist.reverse();
        this.undoQueue.addFirst(2);
        this.lastOperationWasAnUndo = false;
    }

    /**
     * Uses {@link Random#nextInt(int)} to iterate to a random song in the playlist.
     * Randomly calculate an index of a song to jump to, and then start playing that song.
     * Optionally, consider what optimization can lower the number of {@code .next()} calls.
     * <p>
     * Note that this is just a one-time randomization; calling {@link StaticQuackify#nextSong()}
     * after going to a random song should return the song that comes next after the song we jump to.
     * <p>
     * You should use the range [0, n) for generating your random index, using the Random
     * from the constructor. You must use Random.randInt(b) to pick a random number.
     * You must use the one-argument method, where b is the exclusive upper bound.
     *
     * @return the song that we randomly jump to
     * @throws IllegalStateException if the playlist is in a stopped state
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public String randomSong() {
        if (!this.playing) {
            throw new IllegalStateException("Playlist has to be playing.");
        }
        if (this.randomGenerator == null) {
            this.randomGenerator = new Random(123L);
        }

        //  Get the song
        int randIndex = randomGenerator.nextInt(this.playlist.size());
        String chosenSong = this.playlist.get(randIndex);

        this.queue = this.playlist.iterator();
        do {
            this.currentSong = this.queue.next();
        } while (!chosenSong.equals(this.currentSong));

        return this.currentSong;
    }

    /**
     * Determines whether the playlist itself (i.e., the list of song names) is a
     * palindrome.
     * <p>
     * Compare song names directly to each other, as the comparison is case-sensitive.
     *
     * @return whether the playlist itself is a palindrome
     * @throws IllegalStateException if the playlist is empty
     * @implNote do not use an array directly. You must use your ArrayDeque.
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public boolean isPalindrome() {
        if (this.playlist.size() == 0) {
            throw new IllegalStateException("The playlist is empty!");
        }
        if (this.playlist.size() % 2 == 0) {
            return false;
        }

        implement.ArrayDeque<String> tmp = new ArrayDeque<>(this.playlist);
        for (int i = 0; i < tmp.size() / 2; i++) {
            String left = tmp.removeFirst();
            String right = tmp.removeLast();
            if (!left.equals(right)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Undoes the most recent structural change from the playlist.
     * <p>
     * Structural changes include those made in {@link StaticQuackify#addSong(String)}
     * and {@link StaticQuackify#removeSong(String)}.
     * <p>
     * The operations should include the index in mind such that it recovers the order
     * properly in addition to the elements' existence.
     *
     * @throws IllegalStateException if the playlist is in a playing state,
     *                               or if there are no operations to undo
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public void undo() {
        if (this.playing || this.undoQueue.size() == 0) {
            throw new IllegalStateException("Playlist is either playing or has not had any operations.");
        }
        int lastOperation = this.undoQueue.removeFirst();
        this.lastOperationWasAnUndo = true;

        switch (lastOperation) {
        case 0: // undo an add
            this.removeSong(this.songOfLastOperation);
            this.redoQueue.addFirst(0);
            break;
        case 1: // undo a remove
            this.addSongBackAtIndex(this.songOfLastOperation, this.locationOfLastOperation);
            this.redoQueue.addFirst(1);
            break;
        case 2: // undo a reverse
            this.reverse();
            this.redoQueue.addFirst(2);
            break;
        default:
            break;
        }
    }

    /**
     * Redoes the most recent structural change undone from the playlist.
     * <p>
     * Structural changes include those made in {@link StaticQuackify#addSong(String)}
     * and {@link StaticQuackify#removeSong(String)}.
     * <p>
     * The operations should include the index in mind such that it recovers the order
     * properly in addition to the elements' existence. After an undo, if any new
     * structural modification occurs, the redo history should be cleared, since
     * redoing and undoing would no longer reconstruct the playlist correctly.
     *
     * @throws IllegalStateException if the playlist is in a playing state,
     *                               or if there are no operations to redo
     * @implSpec {@code O(n)} runtime
     */
    @Override
    public void redo() {
        if (this.playing || this.redoQueue.size() == 0) {
            throw new IllegalStateException("Playlist is either playing or there is nothing to redo.");
        }
        int lastOperation = this.redoQueue.removeFirst();
        this.lastOperationWasAnUndo = false;

        switch (lastOperation) {
        case 0: // redo an add undo (i.e. undo a remove)
            this.addSongBackAtIndex(this.songOfLastOperation, this.locationOfLastOperation);
            this.undoQueue.addFirst(0);
            break;
        case 1: // redo a remove undo (i.e. undo an add, but at specified location)
            this.removeSongAtIndex(this.locationOfLastOperation);
            this.undoQueue.addFirst(1);
            break;
        case 2: // redo a reverse undo
            this.reverse();
            this.undoQueue.addFirst(2);
            break;
        default:
            break;
        }
    }

    /**
     * Get the current playlist as an iterator
     *
     * @return iterator to iterate through the playlist
     */
    @Override
    public Iterator<String> iterator() {
        return this.playlist.iterator();
    }

    /**
     * Add the given song back to the playlist at its specified location
     *
     * @param song The song to add back to the playlist
     * @param index The location to add the song back to
     */
    private void addSongBackAtIndex(String song, int index) {
        int i = 0;
        EndlessLinkedList<String> tmpPlaylist = new EndlessLinkedList<>();
        for (String s : this.playlist) {
            if (index == i) {
                tmpPlaylist.addLast(song);
            }

            tmpPlaylist.addLast(s);
            i++;

            if (i == this.size() - 1) {
                break;
            }
        }
        this.songOfLastOperation = song;
        this.locationOfLastOperation = index;
        this.playlist = tmpPlaylist;
    }

    /**
     * Remove a song from the playlist at the specified location
     *
     * @param index Location of the song to be removed
     */
    private void removeSongAtIndex(int index) {
        int i = 0;
        EndlessLinkedList<String> tmpPlaylist = new EndlessLinkedList<>();
        for (String s : this.playlist) {
            if (index == i) {
                this.songOfLastOperation = s;
                i++;
                continue;
            } else {
                tmpPlaylist.addLast(s);
            }

            i++;
            if (i == this.size()) {
                break;
            }
        }
        this.locationOfLastOperation = index;
        this.playlist = tmpPlaylist;
    }
}
