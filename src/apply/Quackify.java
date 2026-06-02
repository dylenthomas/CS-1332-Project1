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
    private final implement.ArrayDeque<Operation<String>> undoDeque;
    private final implement.ArrayDeque<Operation<String>> redoDeque;

    private enum operationType {
        ADD,
        REMOVE,
        REVERSE
    }

    /**
     * Create instance of Quackify
     */
    public Quackify() {
        this.playing = false;
        this.playlist = new EndlessLinkedList<>();
        this.currentSong = "";
        this.redoDeque = new ArrayDeque<>();
        this.undoDeque = new ArrayDeque<>();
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
        int index = this.internalAddSong(song);
        this.undoDeque.addFirst(new Operation<>(song, index, operationType.ADD));
        this.redoDeque.clear();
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
        int index = this.internalRemoveSong(song);
        this.undoDeque.addFirst(new Operation<>(song, index, operationType.REMOVE));
        this.redoDeque.clear();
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
        this.internalReverse();
        this.redoDeque.clear();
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
        if (this.playing || this.undoDeque.size() == 0) {
            throw new IllegalStateException("Playlist is either playing or has not had any operations.");
        }
        Operation<String> lastOperation = this.undoDeque.removeFirst();
        operationType lastOperationType = lastOperation.operation();

        switch (lastOperationType) {
        case ADD:
            this.internalRemoveSong(lastOperation.data());
            this.redoDeque.addFirst(
                    new Operation<>(lastOperation.data(), lastOperation.location(), operationType.ADD)
            );
            break;
        case REMOVE:
            this.addSongBackAtIndex(lastOperation.data(), lastOperation.location());
            this.redoDeque.addFirst(
                    new Operation<>(lastOperation.data(), lastOperation.location(), operationType.REMOVE)
            );
            break;
        case REVERSE:
            this.internalReverse();
            this.redoDeque.addFirst(
                    new Operation<>(lastOperation.data(), lastOperation.location(), operationType.REVERSE)
            );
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
        if (this.playing || this.redoDeque.size() == 0) {
            throw new IllegalStateException("Playlist is either playing or there is nothing to redo.");
        }
        Operation<String> lastUndo = this.redoDeque.removeFirst();
        operationType lastUndoType = lastUndo.operation();

        switch (lastUndoType) {
        case ADD: // reverse an add undo, so add song back
            this.addSongBackAtIndex(lastUndo.data(), lastUndo.location());
            break;
        case REMOVE: // reverse a remove undo, so remove song
            this.removeSongAtIndex(lastUndo.location());
            break;
        case REVERSE:
            this.internalReverse(); // Adds to undo queue
            break;
        default:
            break;
        }
    }

    /**
     * Add the given song back to the playlist at its specified location
     *
     * @param song The song to add back to the playlist
     * @param index The location to add the song back to
     */
    private void addSongBackAtIndex(String song, int index) {
        int i = 0;
        if (this.playlist.size() == 0) {
            this.internalAddSong(song);
        } else {
            EndlessLinkedList<String> tmpPlaylist = new EndlessLinkedList<>();
            for (String s : this.playlist) {
                if (index == i) {
                    tmpPlaylist.addLast(song);
                }

                tmpPlaylist.addLast(s);
                i++;

                if (i >= this.size()) {
                    break;
                }
            }
            this.playlist = tmpPlaylist;
        }

        this.undoDeque.addFirst(new Operation<>(song, index, operationType.ADD));
    }

    /**
     * Remove a song from the playlist at the specified location
     *
     * @param index Location of the song to be removed
     */
    private void removeSongAtIndex(int index) {
        int i = 0;
        String song = "";
        EndlessLinkedList<String> tmpPlaylist = new EndlessLinkedList<>();
        for (String s : this.playlist) {
            if (index == i) {
                song = s;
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
        this.undoDeque.addFirst(new Operation<>(song, index, operationType.REMOVE));
        this.playlist = tmpPlaylist;
    }

    /**
     * Removes the first occurrence of a song from the playlist by song.
     *
     * @param song the song to remove from the playlist
     * @return index of the removed song
     * @throws IllegalStateException    if the playlist is in a playing state
     * @throws IllegalArgumentException if {@code song} is {@code null}
     * @throws IllegalArgumentException if {@code song} is {@code null} or an empty string
     * @implSpec {@code O(n)} runtime
     */
    private int internalRemoveSong(String song) {
        if (this.playing) {
            throw new IllegalStateException("Playlist is playing.");
        }
        if (song == null || song.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty.");
        }

        // Find the location of the song we are removing incase we undo
        Iterator<String> tmpQueue = this.playlist.iterator();
        String current = tmpQueue.next();
        int index = 0;
        while (!current.equals(song) && index < this.playlist.size()) {
            current = tmpQueue.next();
            index++;
        }

        // Actually remove the song
        this.playlist.removeValue(song);
        return index;
    }

    /**
     * Reverses the playlist.
     *
     * @throws IllegalStateException if the playlist is empty or playing music
     * @implSpec <p> {@code O(n)} runtime
     * <p> {@code O(1)} auxiliary space
     */
    private void internalReverse() {
        if (this.playlist.size() == 0 || this.playing) {
            throw new IllegalStateException("Playlist is playing or empty.");
        }

        this.playlist.reverse();
        this.undoDeque.addFirst(new Operation<>(null, null, operationType.REVERSE));
    }

    /**
     * Adds a song to the top of the playlist.
     *
     * @param song the song to add to the playlist
     * @return the location the song was added to
     * @throws IllegalStateException    if the playlist is in a playing state
     * @throws IllegalArgumentException if {@code song} is {@code null} or an empty string
     * @implSpec {@code O(1)} runtime
     */
    private int internalAddSong(String song) {
        if (this.playing) {
            throw new IllegalStateException("Playlist is playing.");
        }
        if (song == null || song.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty.");
        }

        this.playlist.addFirst(song);
        return 0;
    }

    private record Operation<T>(T data, Integer location, operationType operation) {
        /**
         * Create a container to store each operation with its associated data
         *
         * @param data      The data that was operated on (can be null in the case of reverse)
         * @param location  Where in the playlist it was done (can be null in the case of reverse)
         * @param operation What type of operation was preformed
         * @throws IllegalArgumentException if operation is null
         */
        private Operation {
            if (operation == null) {
                throw new IllegalArgumentException("Cannot add null operation to operation deque");
            }
        }
    }
}
