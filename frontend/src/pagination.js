export const MAX_PAGE = 1000;

export function canGoNext(page, totalPages) {
    return page < MAX_PAGE && page < totalPages - 1;
}

export function getNextPage(page, totalPages) {
    return Math.min(
        page + 1,
        MAX_PAGE,
        Math.max(0, totalPages - 1)
    );
}