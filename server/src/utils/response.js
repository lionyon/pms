class ApiResponse {
  static success(data, message = '操作成功', meta = null) {
    const response = { success: true, code: 200, message, data };
    if (meta) response.meta = meta;
    return response;
  }

  static paginated(rows, total, page, pageSize) {
    return ApiResponse.success(rows, '操作成功', {
      total,
      page,
      pageSize,
      totalPages: Math.ceil(total / pageSize),
      hasMore: page * pageSize < total,
    });
  }

  static created(data, message = '创建成功') {
    return { success: true, code: 201, message, data };
  }

  static noContent(message = '操作成功') {
    return { success: true, code: 204, message };
  }
}

module.exports = ApiResponse;