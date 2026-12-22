import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { UserService } from './user.service';

describe('UserService', () => {
  let service: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(UserService);
  });

  it('obtains the CSRF cookie before submitting credentials', () => {
    const http = TestBed.inject(HttpTestingController);
    try {
      service.login({ id: null, email: 'user@example.org', password: 'test-only', profile: '' }).subscribe();
      http.expectNone('/api/auth');
      const csrf = http.expectOne({ method: 'GET', url: '/api/csrf' });
      document.cookie = 'XSRF-TOKEN=test-token; Path=/';
      csrf.flush(null, { status: 204, statusText: 'No Content' });
      const login = http.expectOne({ method: 'POST', url: '/api/auth' });
      expect(login.request.headers.get('X-XSRF-TOKEN')).toBe('test-token');
      login.flush({});
      http.verify();
    } finally {
      document.cookie = 'XSRF-TOKEN=; Max-Age=0; Path=/';
    }
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
