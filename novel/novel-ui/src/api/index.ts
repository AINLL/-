import { http } from './client'
import type {
  AdminDashboardDto,
  ApiResponse,
  AuthorStatsDto,
  BookshelfItemDto,
  CategoryDto,
  ChapterItemDto,
  ChapterReadDto,
  CommentThreadDto,
  ExtractedChapterDocumentDto,
  NewsDetailDto,
  NewsSummaryDto,
  NovelDetailDto,
  NovelSummaryDto,
  PageResponse,
  PendingAuthorDto,
  PendingChapterDto,
  PendingNovelDto,
  RechargeRecordDto,
  SiteBannerDto,
  TagDto,
  UserProfileDto,
} from './types'

async function unwrap<T>(p: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const { data } = await p
  if (!data.ok) {
    throw new Error(data.message || '请求失败')
  }
  return data.data as T
}

export const api = {
  categories: () => unwrap(http.get<ApiResponse<CategoryDto[]>>('/api/categories')),

  tags: () => unwrap(http.get<ApiResponse<TagDto[]>>('/api/tags')),

  banners: () => unwrap(http.get<ApiResponse<SiteBannerDto[]>>('/api/banners')),

  novelsRecommend: (page = 0, size = 12) =>
    unwrap(http.get<ApiResponse<PageResponse<NovelSummaryDto>>>('/api/novels/recommend', { params: { page, size } })),

  novelsRank: (page = 0, size = 12) =>
    unwrap(http.get<ApiResponse<PageResponse<NovelSummaryDto>>>('/api/novels/rank', { params: { page, size } })),

  novelsSearch: (params: {
    categoryId?: number
    keyword?: string
    minWordCount?: number
    maxWordCount?: number
    tagId?: number
    novelStatus?: string
    page?: number
    size?: number
  }) =>
    unwrap(
      http.get<ApiResponse<PageResponse<NovelSummaryDto>>>('/api/novels/search', {
        params: {
          categoryId: params.categoryId,
          keyword: params.keyword,
          minWordCount: params.minWordCount,
          maxWordCount: params.maxWordCount,
          tagId: params.tagId,
          novelStatus: params.novelStatus,
          page: params.page ?? 0,
          size: params.size ?? 12,
        },
      }),
    ),

  novelDetail: (id: number) => unwrap(http.get<ApiResponse<NovelDetailDto>>(`/api/novels/${id}`)),

  novelTip: (id: number, body: { amountCoins: string; message?: string }) =>
    unwrap(http.post<ApiResponse<void>>(`/api/novels/${id}/tips`, body)),

  chapterRead: (novelId: number, chapterId: number) =>
    unwrap(http.get<ApiResponse<ChapterReadDto>>(`/api/novels/${novelId}/chapters/${chapterId}`)),

  comments: (novelId: number) =>
    unwrap(http.get<ApiResponse<CommentThreadDto[]>>(`/api/novels/${novelId}/comments`)),

  commentPost: (novelId: number, body: { content: string; parentId?: number | null }) =>
    unwrap(http.post<ApiResponse<CommentThreadDto>>(`/api/novels/${novelId}/comments`, body)),

  newsList: (page = 0, size = 10) =>
    unwrap(http.get<ApiResponse<PageResponse<NewsSummaryDto>>>('/api/news', { params: { page, size } })),

  newsDetail: (id: number) => unwrap(http.get<ApiResponse<NewsDetailDto>>(`/api/news/${id}`)),

  login: (username: string, password: string) =>
    unwrap(http.post<ApiResponse<{ token: string }>>('/api/auth/login', { username, password })),

  register: (body: { username: string; password: string; email?: string; nickname?: string; sex?: number }) =>
    unwrap(http.post<ApiResponse<{ token: string }>>('/api/auth/register', body)),

  me: () => unwrap(http.get<ApiResponse<UserProfileDto>>('/api/auth/me')),

  applyAuthor: (penName: string) =>
    unwrap(http.post<ApiResponse<UserProfileDto>>('/api/account/apply-author', { penName })),

  updateProfile: (body: { nickname?: string; email?: string; sex?: number | null; photoUrl?: string }) =>
    unwrap(http.patch<ApiResponse<UserProfileDto>>('/api/account/profile', body)),

  recharge: (amountCoins: string) =>
    unwrap(http.post<ApiResponse<UserProfileDto>>('/api/account/recharge', { amountCoins })),

  rechargeHistory: () => unwrap(http.get<ApiResponse<RechargeRecordDto[]>>('/api/account/recharge-history')),

  bookshelfList: () => unwrap(http.get<ApiResponse<BookshelfItemDto[]>>('/api/me/bookshelf')),

  bookshelfAdd: (novelId: number) => unwrap(http.post<ApiResponse<void>>(`/api/me/bookshelf/${novelId}`)),

  bookshelfRemove: (novelId: number) => unwrap(http.delete<ApiResponse<void>>(`/api/me/bookshelf/${novelId}`)),

  authorNovels: (page = 0, size = 20) =>
    unwrap(http.get<ApiResponse<PageResponse<NovelSummaryDto>>>('/api/author/novels', { params: { page, size } })),

  authorNovelDetail: (novelId: number) =>
    unwrap(http.get<ApiResponse<NovelDetailDto>>(`/api/author/novels/${novelId}`)),

  authorStats: () => unwrap(http.get<ApiResponse<AuthorStatsDto[]>>('/api/author/stats')),

  authorCreateNovel: (body: {
    title: string
    categoryId: number
    coverUrl?: string
    intro?: string
    tagIds?: number[]
  }) => unwrap(http.post<ApiResponse<NovelSummaryDto>>('/api/author/novels', body)),

  /** 更新作品封面图 URL；coverUrl 传空字符串可清除封面 */
  authorUpdateNovelCover: (novelId: number, body: { coverUrl: string }) =>
    unwrap(http.patch<ApiResponse<NovelSummaryDto>>(`/api/author/novels/${novelId}/cover`, body)),

  authorAddChapter: (novelId: number, body: ChapterPayload) =>
    unwrap(http.post<ApiResponse<ChapterItemDto>>(`/api/author/novels/${novelId}/chapters`, body)),

  /** 上传 .txt（UTF-8）或 .docx，服务端解析正文填入章节编辑器 */
  authorExtractChapterDocument: (file: File) => {
    const fd = new FormData()
    fd.append('file', file)
    return unwrap(http.post<ApiResponse<ExtractedChapterDocumentDto>>('/api/author/documents/extract', fd))
  },

  adminDashboard: () => unwrap(http.get<ApiResponse<AdminDashboardDto>>('/api/admin/dashboard')),

  adminPendingNovels: () => unwrap(http.get<ApiResponse<PendingNovelDto[]>>('/api/admin/pending/novels')),

  adminApproveNovel: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/novels/${id}/approve`)),

  adminRejectNovel: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/novels/${id}/reject`)),

  adminPendingChapters: () => unwrap(http.get<ApiResponse<PendingChapterDto[]>>('/api/admin/pending/chapters')),

  adminApproveChapter: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/chapters/${id}/approve`)),

  adminRejectChapter: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/chapters/${id}/reject`)),

  adminPendingAuthors: () => unwrap(http.get<ApiResponse<PendingAuthorDto[]>>('/api/admin/pending/authors')),

  adminApproveAuthor: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/authors/${id}/approve`)),

  adminRejectAuthor: (id: number) => unwrap(http.post<ApiResponse<void>>(`/api/admin/pending/authors/${id}/reject`)),

  adminBanners: () => unwrap(http.get<ApiResponse<SiteBannerDto[]>>('/api/admin/banners')),

  adminSaveBanner: (body: {
    id?: number | null
    imageUrl: string
    linkUrl?: string | null
    title?: string | null
    sortOrder: number
    enabled: boolean
  }) => unwrap(http.post<ApiResponse<SiteBannerDto>>('/api/admin/banners', body)),

  adminDeleteBanner: (id: number) => unwrap(http.delete<ApiResponse<void>>(`/api/admin/banners/${id}`)),
}

type ChapterPayload = {
  title: string
  chapterIndex: number
  content: string
  vip: boolean
  coinPrice: number
}
