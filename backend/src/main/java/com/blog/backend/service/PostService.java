package com.blog.backend.service;

import com.blog.backend.dto.PostRequest;
import com.blog.backend.dto.PostResponse;
import com.blog.backend.dto.PostUpdateRequest;
import com.blog.backend.entity.Post;
import com.blog.backend.entity.User;
import com.blog.backend.repository.PostRepository;
import com.blog.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PostResponse create(PostRequest request, String email) {
        // the author is the logged-in user (taken from the token)
        User author = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Post post = new Post();
        post.setTitle(request.title());
        post.setContent(request.content());
        post.setAuthor(author);

        return toResponse(postRepository.save(post));
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> list(String search, Pageable pageable) {
        Page<Post> page = (search == null || search.isBlank())
                ? postRepository.findAll(pageable)
                : postRepository.findByTitleContainingIgnoreCase(search, pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PostResponse get(Long id) {
        return toResponse(findPost(id));
    }

    @Transactional
    public PostResponse update(Long id, PostUpdateRequest request, String email, boolean admin) {
        Post post = findPost(id);
        checkOwner(post, email, admin);   // only the owner (or an admin) may edit
        post.setTitle(request.title());
        post.setContent(request.content());
        return toResponse(post);
    }

    @Transactional
    public void delete(Long id, String email, boolean admin) {
        Post post = findPost(id);
        checkOwner(post, email, admin);   // only the owner (or an admin) may delete
        postRepository.delete(post);
    }

    // The ownership check: 403 Forbidden if it is not your post
    private void checkOwner(Post post, String email, boolean admin) {
        if (!admin && !post.getAuthor().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change your own posts");
        }
    }

    private Post findPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getName(),
                post.getCreatedAt()
        );
    }
}