export type ApiResponse<T> = {
  ok: boolean
  message?: string | null
  data: T | null
}

export type PageResponse<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type CategoryDto = { id: number; name: string; sortOrder: number }

export type TagDto = { id: number; name: string }

export type SiteBannerDto = {
  id: number
  imageUrl: string
  linkUrl: string | null
  title: string | null
  sortOrder: number
  enabled: boolean
}

export type NovelSummaryDto = {
  id: number
  title: string
  authorName: string
  categoryId: number | null
  categoryName: string | null
  coverUrl: string | null
  intro: string | null
  status: string
  auditStatus: string
  wordCount: number
  visitCount: number
  recommendScore: number
  tagNames: string[]
}

export type ChapterItemDto = {
  id: number
  title: string
  chapterIndex: number
  vip: boolean
  coinPrice: number
  publishAt: string
}

export type NovelDetailDto = NovelSummaryDto & {
  authorId: number
  createdAt: string
  updatedAt: string
  chapters: ChapterItemDto[]
}

export type ChapterReadDto = {
  novelId: number
  novelTitle: string
  chapterId: number
  chapterTitle: string
  chapterIndex: number
  content: string | null
  vip: boolean
  prevChapterId: number | null
  nextChapterId: number | null
}

export type CommentThreadDto = {
  id: number
  userNickname: string
  content: string
  createdAt: string
  replies: CommentThreadDto[]
}

export type NewsSummaryDto = {
  id: number
  title: string
  summary: string | null
  publishedAt: string
}

export type NewsDetailDto = NewsSummaryDto & { content: string | null }

export type UserProfileDto = {
  id: number
  username: string
  email: string | null
  nickname: string | null
  sex: number | null
  photoUrl: string | null
  role: string
  coinBalance: string
  penName: string | null
  authorProfileStatus: string | null
}

export type BookshelfItemDto = {
  id: number
  novelId: number
  novelTitle: string
  coverUrl: string | null
  lastChapterId: number | null
  lastChapterTitle: string | null
  lastReadAt: string
  savedAt: string
}

export type RechargeRecordDto = {
  id: number
  type: string
  amountCoins: string
  status: string
  createdAt: string
  remark: string | null
}

export type AuthorStatsDto = {
  novelId: number
  novelTitle: string
  tipCount: number
  tipTotalCoins: string
  bookshelfCount: number
}

export type PendingNovelDto = {
  id: number
  title: string
  authorId: number
  authorName: string
  status: string
  auditStatus: string
  createdAt: string
}

export type PendingChapterDto = {
  id: number
  novelId: number
  novelTitle: string
  title: string
  chapterIndex: number
  auditStatus: string
  publishAt: string
}

export type PendingAuthorDto = {
  profileId: number
  userId: number
  username: string
  penName: string
  status: string
  createdAt: string
}

export type AdminDashboardDto = {
  userCount: number
  novelCount: number
  chapterCount: number
  newsCount: number
}

export type ExtractedChapterDocumentDto = {
  content: string
  fileName: string
}
