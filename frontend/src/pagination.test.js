import { describe, it, expect } from 'vitest';
import {
    MAX_PAGE,
    canGoNext,
    getNextPage,
} from './pagination';

describe('Pagination boundaries', () => {

    it('allows moving to the next valid page', () => {
        expect(canGoNext(0, 3)).toBe(true);
        expect(getNextPage(0, 3)).toBe(1);
    });

    it('stops at the last result page', () => {
        expect(canGoNext(2, 3)).toBe(false);
        expect(getNextPage(2, 3)).toBe(2);
    });

    it('never advances beyond API page 1000', () => {
        const totalPages = 2000;

        expect(canGoNext(999, totalPages)).toBe(true);
        expect(getNextPage(999, totalPages)).toBe(1000);

        expect(canGoNext(MAX_PAGE, totalPages)).toBe(false);
        expect(getNextPage(MAX_PAGE, totalPages)).toBe(1000);
    });

    it('handles an empty result', () => {
        expect(canGoNext(0, 0)).toBe(false);
        expect(getNextPage(0, 0)).toBe(0);
    });

});