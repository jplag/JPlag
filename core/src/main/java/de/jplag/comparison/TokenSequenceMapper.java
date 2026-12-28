package de.jplag.comparison;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.IntSupplier;

import de.jplag.SharedTokenType;
import de.jplag.Submission;
import de.jplag.SubmissionSet;
import de.jplag.Token;
import de.jplag.TokenType;
import de.jplag.logging.ProgressBarLogger;
import de.jplag.logging.ProgressBarType;

/**
 * Maps the tokens in a submission to integer IDs for usage in the {@link GreedyStringTiling} algorithm. Each token type
 * will be assigned a unique number. The token lists in that form can be queried by calling
 * {@link TokenSequenceMapper#getTokenSequenceFor(Submission)}.
 */
public class TokenSequenceMapper {
    private final Map<TokenType, Integer> tokenTypeToId;
    private final Map<Submission, int[]> submissionToTokenSequence;
    private final IntSupplier encodingSupplier;

    /**
     * Creates the submission to token ID mapping for a set of submissions. This will also show the progress to the user
     * using the {@link ProgressBarLogger}.
     * @param submissionSet is the set of submissions to process.
     */
    public TokenSequenceMapper(SubmissionSet submissionSet) {
        tokenTypeToId = new HashMap<>();
        submissionToTokenSequence = new IdentityHashMap<>();
        encodingSupplier = new RandomGenerator();

        tokenTypeToId.put(SharedTokenType.FILE_END, 0);

        addSubmissions(submissionSet);
        if (submissionSet.hasBaseCode()) {
            addSingleSubmission(submissionSet.getBaseCode());
        }
    }

    private void addSubmissions(SubmissionSet submissionSet) {
        ProgressBarLogger.iterate(ProgressBarType.TOKEN_SEQUENCE_CREATION, submissionSet.getSubmissions(), this::addSingleSubmission);
    }

    private void addSingleSubmission(Submission submission) {
        List<Token> tokens = submission.getTokenList();
        int[] tokenSequence = new int[tokens.size()];
        for (int i = 0; i < tokens.size(); i++) {
            TokenType type = tokens.get(i).getType();
            tokenTypeToId.computeIfAbsent(type, _ -> encodingSupplier.getAsInt());
            tokenSequence[i] = tokenTypeToId.get(type);
        }
        submissionToTokenSequence.put(submission, tokenSequence);
    }

    /**
     * Queries the token IDs for a single submission. Each number in the array corresponds to one token from the submission.
     * The {@link SharedTokenType#FILE_END} token is guaranteed to be mapped to 0.
     * @param submission The submission to query.
     * @return the integer-based token-sequence.
     */
    public int[] getTokenSequenceFor(Submission submission) {
        return submissionToTokenSequence.get(submission);
    }

    /**
     * Provides a simple encoding for token types. Note: Using this token type encoding tends to lead to many collisions of
     * rolling hashes.
     */
    private static class CountGenerator implements IntSupplier {
        private int count = 1;

        @Override
        public int getAsInt() {
            return count++;
        }
    }

    /**
     * Provides a pseudo-randomized encoding for token types.
     */
    private static class RandomGenerator implements IntSupplier {
        private final Random random = new Random(1996);

        @Override
        public int getAsInt() {
            return random.nextInt();
        }
    }

    /**
     * Provides Fibonacci numbers as an encoding for token types.
     */
    private static class FibonacciGenerator implements IntSupplier {
        private int secondToLast = 0;
        private int last = 1;
        private int index = 0;

        FibonacciGenerator(int offset) {
            for (int i = 0; i < offset; i++) {
                getAsInt();
            }
        }

        @Override
        public int getAsInt() {
            if (index < 2)
                return index++;

            last += secondToLast;
            secondToLast = last - secondToLast;
            return last;
        }
    }
}
